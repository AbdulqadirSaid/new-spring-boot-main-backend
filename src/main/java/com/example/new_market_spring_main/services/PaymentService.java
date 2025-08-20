package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.mail.MailService;
import com.example.new_market_spring_main.models.Booking;
import com.example.new_market_spring_main.models.Notification;
import com.example.new_market_spring_main.models.Payment;
import com.example.new_market_spring_main.repositories.BookingRepository;
import com.example.new_market_spring_main.repositories.NotificationRepository;
import com.example.new_market_spring_main.repositories.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private MailService mailService;

    @Autowired
    private NotificationRepository notificationRepository;

    // Constructor-based injection (optional since you are using @Autowired)
    public PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    // Creates a payment for a given booking
    public Payment createPayment(Long bookingId) {
        // Find the booking by ID
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() ->
                new RuntimeException("Booking not found with id: " + bookingId));

        // Use the booking's total price
        double totalAmount = booking.getTotalPrice();

        // Create and populate the Payment object
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(totalAmount);               // Expected amount
        payment.setPayedAmount(0);          // Automatically set as paid in full
        payment.setControlNumber(generateControlNumber());
        payment.setPaymentDate(LocalDate.now());
        payment.setStatus("INCOMPLETE");                // Automatically complete

        return paymentRepository.save(payment);
    }

    // Generates a unique control number
    private String generateControlNumber() {
        return "ABDUL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // Fetch all payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Fetch a payment by ID
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id).orElse(null);
    }

    // Delete a payment by ID
    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }



//    public String payWithControlNumber(String controlNumber, double amountPaidNow) {
//        Payment payment = paymentRepository.findByControlNumber(controlNumber)
//                .orElseThrow(() -> new RuntimeException("Payment with control number not found: " + controlNumber));
//
//        double currentPaid = payment.getPayedAmount();
//        double totalRequired = payment.getAmount();
//
//        if (currentPaid >= totalRequired) {
//            return "Payment already completed.";
//        }
//
//        double newTotalPaid = currentPaid + amountPaidNow;
//
//        if (newTotalPaid > totalRequired) {
//            double overPay = newTotalPaid - totalRequired;
//            return "Payment failed. You are trying to overpay by " + overPay + " TZS.";
//        }
//
//        payment.setPayedAmount(newTotalPaid);
//        payment.setPaymentDate(LocalDate.now());
//
//        String emailMessage;
//        String statusMessage;
//
//        if (newTotalPaid == totalRequired) {
//            payment.setStatus("COMPLETE");
//            statusMessage = "Payment complete. Thank you.";
//            emailMessage = "Hello " + payment.getBooking().getCustomer().getFullName()
//                    + ",\n\nWe have received your full payment of "
//                    + totalRequired + " TZS.\nYour booking is now complete.\n\nThank you!";
//
//
//        } else {
//            payment.setStatus("INCOMPLETE");
//            double remaining = totalRequired - newTotalPaid;
//            statusMessage = "Partial payment accepted. Remaining balance: " + remaining + " TZS.";
//            emailMessage = "Hello " + payment.getBooking().getCustomer().getFullName()
//                    + ",\n\nWe have received your partial payment of "
//                    + amountPaidNow + " TZS.\nTotal Paid: " + newTotalPaid + " TZS.\nRemaining Balance: "
//                    + remaining + " TZS.\n\nPlease complete your payment soon.";
//        }
//
//        paymentRepository.save(payment);
//
//        // Send email notification to customer
//        String customerEmail = payment.getBooking().getCustomer().getEmail();
//        mailService.sendEmail(customerEmail, "Payment Update", emailMessage);
//
//        return statusMessage;
//    }


    public String payWithControlNumber(String controlNumber, double amountPaidNow) {
        Payment payment = paymentRepository.findByControlNumber(controlNumber)
                .orElseThrow(() -> new RuntimeException("Payment with control number not found: " + controlNumber));

        double currentPaid = payment.getPayedAmount();
        double totalRequired = payment.getAmount();

        if (currentPaid >= totalRequired) {
            return "Payment already completed.";
        }

        double newTotalPaid = currentPaid + amountPaidNow;

        if (newTotalPaid > totalRequired) {
            double overPay = newTotalPaid - totalRequired;
            return "Payment failed. You are trying to overpay by " + overPay + " TZS.";
        }

        payment.setPayedAmount(newTotalPaid);
        payment.setPaymentDate(LocalDate.now());

        String emailMessage;
        String statusMessage;

        if (newTotalPaid == totalRequired) {
            payment.setStatus("COMPLETE");
            statusMessage = "Payment complete for your booking for the space."+payment.getBooking().getMarketSpace().getTitle()+ " Thank you.";
            emailMessage = "Hello " + payment.getBooking().getCustomer().getFullName()
                    + ",\n\nWe have received your full payment of "
                    + totalRequired + " TZS. "+ " You Booking For " + payment.getBooking().getMarketSpace().getTitle() +" \nYour booking is now complete.\n\nThank you!";
        } else {
            payment.setStatus("INCOMPLETE");
            double remaining = totalRequired - newTotalPaid;
            statusMessage = "Partial payment accepted. For Your booking of space "+ payment.getBooking().getMarketSpace().getTitle() +" Remaining balance: " + remaining + " TZS.";
            emailMessage = "Hello " + payment.getBooking().getCustomer().getFullName()
                    + ",\n\nWe have received your partial payment of "
                    + amountPaidNow + " TZS.\nTotal Paid: " + newTotalPaid + " TZS.\nRemaining Balance: "
                    + remaining + " TZS.\" You Booking For \"+  " +  "For Your boooking For Space" +payment.getBooking().getMarketSpace().getTitle() +"\n\nPlease complete your payment soon.";
        }

        paymentRepository.save(payment);

        // ✅ Send email
        String customerEmail = payment.getBooking().getCustomer().getEmail();
        mailService.sendEmail(customerEmail, "Payment Update", emailMessage);

        // ✅ Save notification
        Notification notification = new Notification();
        notification.setCustomer(payment.getBooking().getCustomer());
        notification.setMessage(statusMessage);
        notification.setSentAt(java.time.LocalDateTime.now());
        notification.setRead(false);
        notification.setType("PAYMENT");
        notification.setRelatedEntityType("payment");
        notification.setRelatedEntityId(payment.getId());

        notificationRepository.save(notification);

        return statusMessage;
    }

}
