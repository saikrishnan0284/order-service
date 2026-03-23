package com.snp.order_service.controller;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.snp.order_service.client.service.OrderService;
import com.snp.order_service.dto.OrderRequest;
import com.snp.order_service.event.NotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/order")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Order API")
@RequiredArgsConstructor
public class OrderController {
	private static final Logger log = LoggerFactory.getLogger(OrderController.class);
	@Autowired
	private final OrderService orderService;


	@PostMapping("/new")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create a new order", description = "Creates an order with provided details")
	public NotificationResponse placeOrder(@RequestBody OrderRequest orderRequest) {
		System.out.println("Order received New:  " + orderRequest.skuCode() + orderRequest.quantity());
		log.info("Order received: skuCode={}, quantity={}", orderRequest.skuCode(), orderRequest.quantity());
		log.info("Received requested to triggerNotification");
		NotificationResponse response = orderService.placeOrderNew(orderRequest);
		return response;
	}
	
	@PostMapping("/orders")
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create a new order", description = "Creates an order with provided details")
	public NotificationResponse placeOrders(@RequestBody List<OrderRequest> orderRequests) {
		String orderId = "Order Id's : ";
		if(orderRequests !=null && !orderRequests.isEmpty()) {
			for(OrderRequest req : orderRequests) {
				NotificationResponse response = orderService.placeOrderNew(req);
				if(response !=null && response.getOrderId() !=null) {
					orderId +=" - " +  response.getOrderId() ;
				}
			}
		}
		//NotificationResponse response = new NotificationResponse("New Order Request ", UUID.randomUUID().toString(), "OrderPlacedSuccessfully");
		NotificationResponse response = new NotificationResponse("New Order Request ", orderId, "OrderPlacedSuccessfully");
		return response;
	}

}
