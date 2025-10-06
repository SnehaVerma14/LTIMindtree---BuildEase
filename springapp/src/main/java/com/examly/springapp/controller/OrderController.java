package com.examly.springapp.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.examly.springapp.service.RazorpayService;

@RestController
@RequestMapping("/api")
public class OrderController {

    private RazorpayService razorpayService;

    public OrderController(RazorpayService razorpayService){
        this.razorpayService = razorpayService;
    }


    //  * API endpoint to create an order in Razorpay.
    //  *
    //  * @param amount the order amount in INR (to be converted to paise by the service)
    //  * @return ResponseEntity containing the created order details or an error message */

    @PostMapping("/createOrder")
    public ResponseEntity<?> createOrder(@RequestParam int amount) {
        try {
            String orderResponse = razorpayService.createOrder(amount);
            if (orderResponse != null) {
                return ResponseEntity.ok(orderResponse);
            } else {
                return ResponseEntity.badRequest().body("Failed to create Razorpay order.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("An error occurred while creating the order.");
        }
    }

    @PostMapping("/verifyPayment")
    public ResponseEntity<Boolean> verifyPayment(@RequestBody Map<String, String> payload) {
        String orderId = payload.get("orderId");
        String paymentId = payload.get("paymentId");
        String razorpaySignature = payload.get("razorpaySignature");

        boolean isVerified = razorpayService.verifyPayment(orderId, paymentId, razorpaySignature);
        return ResponseEntity.ok(isVerified);
    }

    
}
