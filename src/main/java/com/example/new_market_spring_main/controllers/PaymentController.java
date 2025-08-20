package com.example.new_market_spring_main.controllers;

import com.example.new_market_spring_main.models.Payment;
import com.example.new_market_spring_main.services.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")

public class PaymentController {

    @Autowired
    private  PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/generate-control-number/{bookingId}")
    public ResponseEntity<Payment> createPayment(@PathVariable Long bookingId) {
        try {
            Payment payment = paymentService.createPayment(bookingId);
            return ResponseEntity.ok(payment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }


    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        Payment payment = paymentService.getPaymentById(id);
        if (payment != null) {
            return ResponseEntity.ok(payment);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        paymentService.deletePayment(id);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/pay")
    public ResponseEntity<String> payWithControlNumber(
            @RequestParam String controlNumber,
            @RequestParam double amountPaidNow) {
        try {
            String result = paymentService.payWithControlNumber(controlNumber, amountPaidNow);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
