package com.example.new_market_spring_main.services;

import com.example.new_market_spring_main.mail.MailService;
import com.example.new_market_spring_main.models.Booking;
import com.example.new_market_spring_main.models.Customer;
import com.example.new_market_spring_main.models.MarketSpace;
import com.example.new_market_spring_main.models.Notification;
import com.example.new_market_spring_main.repositories.BookingRepository;
import com.example.new_market_spring_main.repositories.CustomerRepository;
import com.example.new_market_spring_main.repositories.MarketSpaceRepository;
import com.example.new_market_spring_main.repositories.NotificationRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final MarketSpaceRepository marketSpaceRepository;

    public long maximunDays = 30;

    @Autowired
    private MailService mailService;

    @Autowired
    private NotificationRepository notificationRepository;



    @Autowired
    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          MarketSpaceRepository marketSpaceRepository) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.marketSpaceRepository = marketSpaceRepository;
    }





    public Booking createBooking(Booking booking) {
        if (booking.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        Customer customer = validateAndGetCustomer(booking.getCustomer());
        MarketSpace marketSpace = validateAndGetMarketSpace(booking.getMarketSpace());

//        if (booking.getSpace_number() != null) {
//            if (isSpaceNumberBooked(marketSpace.getId(), booking.getSpace_number())) {
//                throw new IllegalArgumentException("The selected space number is already booked.");
//            }
//        }

        validateAvailability(marketSpace, booking.getQuantity(), null);
        validateBookingPeriod(booking.getStartDate(), booking.getEndDate());

        booking.setTotalPrice(calculateTotalPrice(
                marketSpace.getPrice(),
                booking.getStartDate(),
                booking.getEndDate(),
                booking.getQuantity()
        ));

        booking.setStatus(booking.getStatus() == null ? "PENDING" : booking.getStatus());
        booking.setBookingDate(LocalDate.now());

        Booking savedBooking = bookingRepository.save(booking);

        updateMarketSpaceAvailability(savedBooking.getMarketSpace());

        return savedBooking;
    }

    private boolean isSpaceNumberBooked(Long marketSpaceId, Integer spaceNumber) {
        return bookingRepository.existsByMarketSpaceIdAndSpace_numberAndStatusNot(marketSpaceId, spaceNumber, "REJECTED");
    }

    public Booking updateBooking(Long id, Booking bookingDetails) {
        Booking existingBooking = getBookingById(id);

        existingBooking.setStartDate(bookingDetails.getStartDate());
        existingBooking.setEndDate(bookingDetails.getEndDate());
        existingBooking.setQuantity(bookingDetails.getQuantity());

        if (!existingBooking.getCustomer().getId().equals(bookingDetails.getCustomer().getId())) {
            Customer customer = validateAndGetCustomer(bookingDetails.getCustomer());
            existingBooking.setCustomer(customer);
        }

        if (!existingBooking.getMarketSpace().getId().equals(bookingDetails.getMarketSpace().getId())) {
            MarketSpace marketSpace = validateAndGetMarketSpace(bookingDetails.getMarketSpace());
            existingBooking.setMarketSpace(marketSpace);
        }

        validateAvailability(existingBooking.getMarketSpace(), existingBooking.getQuantity(), existingBooking.getId());
        validateBookingPeriod(existingBooking.getStartDate(), existingBooking.getEndDate());

        existingBooking.setTotalPrice(calculateTotalPrice(
                existingBooking.getMarketSpace().getPrice(),
                existingBooking.getStartDate(),
                existingBooking.getEndDate(),
                existingBooking.getQuantity()
        ));

        Booking updatedBooking = bookingRepository.save(existingBooking);

        updateMarketSpaceAvailability(updatedBooking.getMarketSpace());

        return updatedBooking;
    }

    public void deleteBooking(Long id) {
        Booking booking = getBookingById(id);
        MarketSpace marketSpace = booking.getMarketSpace();

        bookingRepository.deleteById(id);

        updateMarketSpaceAvailability(marketSpace);
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id: " + id));
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    private Customer validateAndGetCustomer(Customer customer) {
        if (customer == null || customer.getId() == null) {
            throw new RuntimeException("Customer ID is missing");
        }
        return customerRepository.findById(customer.getId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    private MarketSpace validateAndGetMarketSpace(MarketSpace marketSpace) {
        if (marketSpace == null || marketSpace.getId() == null) {
            throw new RuntimeException("MarketSpace ID is missing");
        }
        return marketSpaceRepository.findById(marketSpace.getId())
                .orElseThrow(() -> new RuntimeException("MarketSpace not found"));
    }

    /**
     * Validate availability of requested quantity in the MarketSpace.
     * Exclude current booking quantity if updating.
     */
    private void validateAvailability(MarketSpace marketSpace, int quantity, Long excludeBookingId) {
        int bookedQuantity = 0;

        if (excludeBookingId == null) {
            // Create operation - get total booked quantity from DB
            bookedQuantity = bookingRepository.sumBookedQuantityByMarketSpace(marketSpace.getId());
        } else {
            // Update operation - exclude current booking quantity from total booked quantity
            bookedQuantity = bookingRepository.sumBookedQuantityByMarketSpace(marketSpace.getId());

            // Get current booking quantity to subtract
            Booking currentBooking = bookingRepository.findById(excludeBookingId)
                    .orElseThrow(() -> new RuntimeException("Booking not found"));

            bookedQuantity -= currentBooking.getQuantity();
        }

        int availableSpaces = marketSpace.getTotalSpaces() - bookedQuantity;

        if (quantity > availableSpaces) {
            throw new IllegalArgumentException("No spaces available. Remaining: " + availableSpaces + ", Requested: " + quantity);
        }
    }

    private void validateBookingPeriod(LocalDate startDate, LocalDate endDate) {
        long daysBetween = endDate.toEpochDay() - startDate.toEpochDay();
        if (daysBetween < maximunDays) {
            throw new IllegalArgumentException(
                    String.format("Minimum booking period is " + maximunDays + " days. Requested: %d days", daysBetween)
            );
        }
    }

    private double calculateTotalPrice(double pricePerDay,
                                       LocalDate startDate,
                                       LocalDate endDate,
                                       int quantity) {
        long daysBetween = endDate.toEpochDay() - startDate.toEpochDay();
        return pricePerDay * daysBetween * quantity;
    }

    /**
     * Update the 'available' flag on MarketSpace.
     * Sets available = false if fully booked, true otherwise.
     */
    private void updateMarketSpaceAvailability(MarketSpace marketSpace) {
        // Load fresh MarketSpace entity (managed) from DB
        MarketSpace freshMarketSpace = marketSpaceRepository.findById(marketSpace.getId())
                .orElseThrow(() -> new RuntimeException("MarketSpace not found"));

        // Calculate total booked quantity from DB
        int bookedQuantity = bookingRepository.sumBookedQuantityByMarketSpace(freshMarketSpace.getId());

        // Determine availability
        boolean isAvailable = bookedQuantity < freshMarketSpace.getTotalSpaces();

        // Update only if changed
        if (freshMarketSpace.isAvailable() != isAvailable) {
            freshMarketSpace.setAvailable(isAvailable);
            marketSpaceRepository.save(freshMarketSpace);
        }
    }


    public Optional<Booking> cancelBooking(Long bookingId) {
        Optional<Booking> optionalBooking = bookingRepository.findById(bookingId);

        optionalBooking.ifPresent(booking -> {
            if (!booking.canBeCancelled()) {
                throw new IllegalStateException("Booking cannot be cancelled");
            }

            booking.setStatus("CANCELLED");
            booking.setStatusUpdatedAt(LocalDateTime.now());
            bookingRepository.save(booking);

            // Send email
            Customer customer = booking.getCustomer();
            String emailBody = "Hello " + customer.getFullName() + ",\n\nYour booking (ID: "
                    + booking.getId() + ") has been CANCELLED.";
            mailService.sendEmail(customer.getEmail(), "Booking Cancelled", emailBody);

            // Insert notification
            Notification notification = new Notification();
            notification.setCustomer(customer);
            notification.setMessage("Your booking (ID: " + booking.getId() + ") has been cancelled.");
            notification.setSentAt(LocalDateTime.now());
            notification.setRead(false);
            notification.setType("BOOKING_CANCELLED");
            notification.setRelatedEntityType("booking");
            notification.setRelatedEntityId(booking.getId());
            notificationRepository.save(notification);
        });

        return optionalBooking;
    }






    // ✅ Approve Booking (with Notification)
    public Booking approveBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found"));

        booking.setStatus("APPROVED");
        booking.setStatusUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        // Send email
        Customer customer = booking.getCustomer();
        MarketSpace space = booking.getMarketSpace();

        String spaceInfo = (space != null) ? space.getTitle() + " (ID: " + space.getId() + ")" : "Unknown space";

        String emailBody = "Hello " + customer.getFullName() + ",\n\nYour booking (ID: "
                + booking.getId() + ") for space " + spaceInfo + " has been APPROVED.";
        mailService.sendEmail(customer.getEmail(), "Booking Approved", emailBody);

        // Insert notification
        Notification notification = new Notification();
        notification.setCustomer(customer);
        notification.setMessage("Your booking (ID: " + booking.getId() + ") for space "
                + spaceInfo + " has been approved.");
        notification.setSentAt(LocalDateTime.now());
        notification.setRead(false);
        notification.setType("BOOKING_APPROVED");
        notification.setRelatedEntityType("booking");
        notification.setRelatedEntityId(booking.getId());
        notificationRepository.save(notification);

        return booking;
    }

}
