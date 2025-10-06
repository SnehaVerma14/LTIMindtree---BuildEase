package com.examly.springapp.service;

import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

import jakarta.annotation.PostConstruct;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service class for integrating Razorpay payment gateway.
 * Handles order creation and payment verification.
 */
@Service
public class RazorpayService {

    private RazorpayClient razorpayClient;

    @Value("${RAZORPAY_SECRET_KEY}")
    private String secretKey;

    @Value("${RAZORPAY_PUBLISHED_KEY}")
    private String publishableKey;

    /**
     * Initializes the Razorpay client after dependency injection.
     * This method is called automatically after the bean is constructed.
     */
    @PostConstruct
    public void init() {
        try {
            razorpayClient = new RazorpayClient(publishableKey.trim(), secretKey.trim());
        } catch (Exception e) {
            System.out.println("Error initializing Razorpay client: " + e.getMessage());
        }
    }

    /**
     * Creates a new Razorpay order with the specified amount.
     *
     * @param amount Amount in INR (will be multiplied by 100 to convert to paise)
     * @return JSON string containing order details including order ID
     */
    public String createOrder(int amount) {
        JSONObject options = new JSONObject();
        options.put("amount", amount * 100); // Razorpay expects amount in paise
        options.put("currency", "INR");
        options.put("receipt", "order_rcptid_11"); // Custom receipt ID
        options.put("payment_capture", 1); // Auto-capture payment

        try {
            return razorpayClient.orders.create(options).toString();
        } catch (Exception e) {
            System.out.println("Error creating Razorpay order: " + e.getMessage());
            return null;
        }
    }

    /**
     * Verifies the Razorpay payment signature to ensure authenticity.
     *
     * @param orderId           Razorpay order ID
     * @param paymentId         Razorpay payment ID
     * @param razorpaySignature Signature received from Razorpay
     * @return true if signature is valid, false otherwise
     */
    public boolean verifyPayment(String orderId, String paymentId, String razorpaySignature) {
        String payload = orderId + '|' + paymentId;
        try {
            return Utils.verifySignature(payload, razorpaySignature, secretKey);
        } catch (Exception e) {
            System.out.println("Error verifying Razorpay signature: " + e.getMessage());
            return false;
        }
    }
}
