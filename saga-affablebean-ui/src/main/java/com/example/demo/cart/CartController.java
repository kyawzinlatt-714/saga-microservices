package com.example.demo.cart;

import java.security.SecureRandom;
import java.util.Objects;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.rabbitlistener.OrderInfo;
import com.example.demo.rabbitlistener.OrderInfoDao;
import com.example.demo.rabbitlistener.OrderInfo.OrderStatus;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/api/ui/products")
@RequiredArgsConstructor
public class CartController {
	private final CartService cartService;
	private final OrderInfoDao orderInfoDao;

	// /api/ui/products/checkout
	@GetMapping("/checkout")
	public String checkoutView() {
		return "cart/checkoutView";
	}

	@PostMapping("/process-checkout")
	public String processCheckout(
			@RequestParam(name="username", required = false) String username,
			@RequestParam("accountNumber") String accountNumber,
			@RequestParam("email") String email,
			@RequestParam("address") String address) {
		
		SecureRandom random = new SecureRandom();
		int num = random.nextInt(10000) + 10000;
		
		// 📌 FIX 1: "#" အစား "-" ပြောင်းထားပါသည် (URL # Fragment truncation မှတ်မိစေရန်)
		String orderCode = "ORDERITEMS-" + num; 
		
		cartService.checkout(username, accountNumber, email, address, orderCode);
		cartService.clearCart();
		return "redirect:/api/ui/products/order-success/" + orderCode;
	}

	// /api/ui/products/order-success/{orderCode}
	@GetMapping("/order-success/{orderCode}")
	public String orderSuccess(@PathVariable("orderCode") String orderNumber, Model model) {
		OrderInfo orderInfo = orderInfoDao.findById(orderNumber).orElse(null);
		
		if (Objects.isNull(orderInfo)) {
			model.addAttribute("orderCode", orderNumber);
			return "orderinfo-loading";
		}
		
		else if (orderInfo.getOrderStatus().equals(OrderStatus.ORDER_SUCCESS)) {
			model.addAttribute("orderCode", orderNumber);
			String msg = """
					Your order has been successfully processed and
					will be delivered within 24 hours.
					""";
			model.addAttribute("msg", msg);
		}
		else if(orderInfo.getOrderStatus().equals(OrderStatus.ORDER_FAIL_FROM_INVENTORY)) {
			String msg= """
					Your order has been cancled because your order
					items are out of stock in our inventory.
					""";
			model.addAttribute("msg", msg);
		}
		else if(orderInfo.getOrderStatus().equals(OrderStatus.ORDER_FAIL_FROM_PAYMENT)) {
			String msg ="""
					Your order has been cancled because you payment
					account has insufficent amount.
					""";
			model.addAttribute("msg", msg);
		}
		
		return "order/orderStatus";
	}

	// /api/ui/products/remove-from-cart/{id}
	@GetMapping("/remove-from-cart/{id}")
	public String removeItem(@PathVariable("id") int id) {
		cartService.removeFromCart(id); 
		return "redirect:/api/ui/products/cart-view";
	}

	@GetMapping("/increase/{id}")
	public String increaseQuanitty(@PathVariable("id") int id) {
		cartService.increaseQuantity(id);
		return "redirect:/api/ui/products/cart-view";
	}

	@GetMapping("/decrease/{id}")
	public String decreaseQuantity(@PathVariable("id") int id) {
		cartService.decreaseQuantity(id);
		return "redirect:/api/ui/products/cart-view";
	}

	// /api/ui/products/clear-cart
	@GetMapping("/clear-cart")
	public String clearCart() {
		cartService.clearCart();
		return "redirect:/api/ui/products/cart-view";
	}

	// /api/ui/products/cart-view
	@GetMapping("/cart-view")
	public String viewCart(Model model) {
		model.addAttribute("cartItems", cartService.getMyCart().getItems());
		return "cart/cartView";
	}

	@ModelAttribute("itemCounts")
	public int itemCounts() {
		return cartService
				.getMyCart()
				.getItems()
				.stream()
				.map(CartItem::getQuantity)
				.mapToInt(Integer::intValue)
				.sum();
	}

	@ModelAttribute("totalPrice")
	public double totalPrice() {
		return cartService
				.getMyCart()
				.getItems()
				.stream()
				.map(c -> c.getPrice() * c.getQuantity())
				.mapToDouble(Double::doubleValue)
				.sum();
	}
}