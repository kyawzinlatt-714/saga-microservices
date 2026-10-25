package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.example.demo.dao.CompansationProductDao;
import com.example.demo.dao.InventoryTransactionLogDao;
import com.example.demo.dao.ProductInventoryDao;
import com.example.demo.ds.CartItem;
import com.example.demo.ds.InventoryTransactionDto;
import com.example.demo.ds.PaymentTransactionDto;
import com.example.demo.entity.CompansationProduct;
import com.example.demo.entity.Inventory;
import com.example.demo.entity.InventoryTransactionLog;
import com.example.demo.entity.InventoryTransactionLog.TransactionStatus;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import static com.example.demo.config.InventoryRabbitMQConfig.*;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductInventoryDao productInventoryDao;
    private final InventoryTransactionLogDao inventoryTransactionLogDao;
    private final CompansationProductDao compansationProductDao;
    private final RabbitTemplate template;
    
    private final Logger logger = LoggerFactory.getLogger(getClass());

    private double totalPrice(List<CartItem> items) {
        return items.stream()
                .mapToDouble(item -> item.quantity() * item.price())
                .sum();
    }

    /**
     * Payment Fail ဖြစ်သွားပါက Inventory Stock များကို ပြန်လည် Rollback (Compensate) ပေးသော Listener
     */
    @Transactional
    @RabbitListener(queues = "payment_fail_queue")
    public void prodcutCompansateFromPaymentFailQueue(String orderId) {
        // 1. Idempotency Check: Transaction Log ထဲတွင် COMPENSATED ဖြစ်ပြီးသားဆိုပါက Skip လုပ်မည်
        Optional<InventoryTransactionLog> existingLog = inventoryTransactionLogDao.findById(orderId);
        if (existingLog.isPresent() && existingLog.get().getStatus() == TransactionStatus.COMPENSATED) {
            logger.info("Order {} is already compensated.", orderId);
            return;
        }

        CompansationProduct product = compansationProductDao
                .findById(orderId)
                .orElse(null);

        if (Objects.isNull(product)) {
            logger.warn("No compensation product data found for orderId: {}", orderId);
            return;
        }

        // 2. Inventory Items များကို Stock ပြန်ပေါင်းပေးမည်
        List<CartItem> cartItems = product.getCartItems();
        for (CartItem item : cartItems) {
            productInventoryDao.findById((long) item.id()).ifPresent(inventory -> {
                inventory.setQuantity(inventory.getQuantity() + item.quantity());
                productInventoryDao.save(inventory);
            });
        }

        // 3. InventoryTransactionLog တွင် Status ကို COMPENSATED သို့ Update/Save လုပ်မည် (LOG ရေးခြင်း)
        InventoryTransactionLog log = existingLog.orElseGet(() -> 
                new InventoryTransactionLog(orderId, TransactionStatus.COMPENSATED)
        );
        log.setStatus(TransactionStatus.COMPENSATED);
        log.setUpdatedAt(LocalDateTime.now());
        inventoryTransactionLogDao.save(log);

        // 4. Record ကို  (Delete) လုပ်မည်
        compansationProductDao.delete(product);

        logger.info("Successfully compensated inventory and logged status COMPENSATED for order: {}", orderId);
        template.convertAndSend(AFFABLEBEAN_EXCHANGE,
        		"inventoryFailedFromPaymentQueue.#",orderId);
    }

    /**
     * Inventory Deduct (Stock နှုတ်ခြင်း) Transaction ကို ဆောင်ရွက်သော Listener
     */
    @Transactional
    @RabbitListener(queues = "inventory_transaction_queue")
    public void inventoryDeductTransaction(InventoryTransactionDto dto) {
        // Idempotency Check
        var existingLog = inventoryTransactionLogDao.findById(dto.orderCode());
        if (existingLog.isPresent()) {
            logger.info("Order {} is already processed with status {}.",
                    dto.orderCode(), existingLog.get().getStatus());
            return;
        }

        List<CartItem> cartItems = dto.cartItems();

        // 1. Stock ပြည့်မီခြင်း ရှိ/မရှိ စစ်ဆေးပြီး Deduct လုပ်မည်
        for (CartItem item : cartItems) {
            Inventory inventory = getProduct((long) item.id());
            if (item.quantity() <= inventory.getQuantity()) {
                inventory.setQuantity(inventory.getQuantity() - item.quantity());
                productInventoryDao.save(inventory);
            } else {
                // Stock မလောက်ပါက Failure Log ရေးပြီး Fail Event ထုတ်မည်
                var inventoryLog = new InventoryTransactionLog(
                        dto.orderCode(),
                        TransactionStatus.FAILED
                );
                inventoryTransactionLogDao.save(inventoryLog);

                template.convertAndSend(
                        AFFABLEBEAN_EXCHANGE,
                        "inventory_fail.#",
                        dto.orderCode()
                );
                return;
            }
        }

        // 2. Deduct အောင်မြင်ကြောင်း Log မှတ်မည်
        InventoryTransactionLog log = new InventoryTransactionLog(
                dto.orderCode(),
                TransactionStatus.DEDUCTED
        );
        inventoryTransactionLogDao.save(log);

        // 3. Payment Fail ဖြစ်ပါက Compensate ပြုလုပ်နိုင်ရန် Order Payload ကို Save လုပ်ထားမည်
        CompansationProduct compansationProduct = new CompansationProduct();
        compansationProduct.setOrderNumber(dto.orderCode());
        compansationProduct.setCartItems(cartItems);
        compansationProductDao.save(compansationProduct);

        // 4. Payment Service သို့ Event ဆက်လက် ပို့ဆောင်မည်
        var paymentDto = new PaymentTransactionDto(
                dto.username(),
                dto.accountNumber(),
                totalPrice(cartItems),
                dto.orderCode()
        );
        template.convertAndSend(
                AFFABLEBEAN_EXCHANGE,
                "payment_transaction.#",
                paymentDto
        );
    }

    private Inventory getProduct(long id) {
        return productInventoryDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));
    }
}