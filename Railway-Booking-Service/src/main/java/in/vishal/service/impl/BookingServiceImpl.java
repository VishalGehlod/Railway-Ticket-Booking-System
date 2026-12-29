
package in.vishal.service.impl;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import feign.FeignException;

import in.vishal.client.TrainClient;
import in.vishal.dto.BookingRequestDTO;
import in.vishal.dto.ScheduleResponseDTO;
import in.vishal.entity.Booking;
import in.vishal.repository.BookingRepository;
import in.vishal.service.BookingService;

@Service
public class BookingServiceImpl implements BookingService {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingServiceImpl.class);

    private final BookingRepository bookingRepository;
    private final TrainClient trainClient;
    private final EmailService emailService;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            TrainClient trainClient,
            EmailService emailService) {

        this.bookingRepository = bookingRepository;
        this.trainClient = trainClient;
        this.emailService = emailService;
    }

    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private boolean isAdmin() {
        return getAuthentication().getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private void validateUserAccess(Long userId) {

        if (isAdmin()) {
            return;
        }

        Map<String, Object> user = trainClient.getUserById(userId);

        String ownerEmail = (String) user.get("email");
        String currentEmail = getAuthentication().getName();

        if (!currentEmail.equalsIgnoreCase(ownerEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access this user's bookings");
        }
    }

    @Override
    public Booking createBooking(BookingRequestDTO request) {

        if (request.getUserId() == null
                || request.getScheduleId() == null
                || request.getNumberOfSeats() == null
                || request.getNumberOfSeats() <= 0) {

            throw new IllegalArgumentException(
                    "Valid user, schedule and seat count are required");
        }

        Map<String, Object> user;

        try {
            user = trainClient.getUserById(request.getUserId());

            if (user == null || user.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found");
            }

        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found");
        }

        validateUserAccess(request.getUserId());

        ScheduleResponseDTO schedule =
                trainClient.getScheduleById(request.getScheduleId());

        if (schedule.getAvailableSeats() < request.getNumberOfSeats()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Not enough seats available");
        }

        Double fare = schedule.getTrain().getFare();
        Double totalFare = fare * request.getNumberOfSeats();

        // Reserve seats in Train Service first
        trainClient.reserveSeats(
                request.getScheduleId(),
                request.getNumberOfSeats());

        Booking booking = new Booking();

        booking.setUserId(request.getUserId());
        booking.setScheduleId(request.getScheduleId());
        booking.setTrainId(schedule.getTrain().getId());
        booking.setNumberOfSeats(request.getNumberOfSeats());
        booking.setTotalFare(totalFare);

        booking.setPnr("PNR" + java.util.UUID.randomUUID()
                .toString().replace("-", "").substring(0, 12).toUpperCase());

        booking.setBookingDate(java.time.LocalDateTime.now());
        booking.setStatus("CONFIRMED");

        try {

            Booking savedBooking = bookingRepository.save(booking);

            // Send booking confirmation email
            try {
                emailService.sendBookingConfirmationEmail(
                        Objects.toString(user.get("email"), ""),
                        Objects.toString(user.get("name"), "Passenger"),
                        savedBooking.getPnr(),
                        schedule.getTrain().getTrainName(),
                        schedule.getTrain().getSource(),
                        schedule.getTrain().getDestination(),
                        String.valueOf(schedule.getJourneyDate()),
                        schedule.getTrain().getDepartureTime(),
                        schedule.getTrain().getArrivalTime(),
                        savedBooking.getNumberOfSeats(),
                        savedBooking.getTotalFare());

            } catch (Exception emailEx) {
                logger.error(
                        "Booking confirmation email could not be sent",
                        emailEx);
            }

            return savedBooking;

        } catch (RuntimeException ex) {

            try {
                trainClient.releaseSeats(
                        request.getScheduleId(),
                        request.getNumberOfSeats());

            } catch (RuntimeException releaseEx) {
                ex.addSuppressed(releaseEx);
            }

            throw ex;
        }
    }

    @Override
    public Booking getBookingById(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Booking not found"));

        validateUserAccess(booking.getUserId());

        return booking;
    }

    @Override
    public Booking getBookingByPnr(String pnr) {

        Booking booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Booking not found"));

        validateUserAccess(booking.getUserId());

        return booking;
    }

    @Override
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Override
    public List<Booking> getBookingsByUserId(Long userId) {

        validateUserAccess(userId);

        return bookingRepository.findByUserIdOrderByBookingDateDesc(userId);
    }

    @Override
    public Booking cancelBooking(Long id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Booking not found"));

        validateUserAccess(booking.getUserId());

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Booking is already cancelled");
        }

        if (!"CONFIRMED".equalsIgnoreCase(booking.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only confirmed bookings can be cancelled");
        }

        // Release the booked seats through Train Service
        trainClient.releaseSeats(
                booking.getScheduleId(),
                booking.getNumberOfSeats());

        // Preserve booking history
        booking.setStatus("CANCELLED");

        Booking cancelledBooking = bookingRepository.save(booking);

        // Send cancellation email
        try {
            Map<String, Object> user =
                    trainClient.getUserById(booking.getUserId());

            ScheduleResponseDTO schedule =
                    trainClient.getScheduleById(booking.getScheduleId());

            emailService.sendCancellationEmail(
                    Objects.toString(user.get("email"), ""),
                    Objects.toString(user.get("name"), "Passenger"),
                    cancelledBooking.getPnr(),
                    schedule.getTrain().getTrainName(),
                    String.valueOf(schedule.getJourneyDate()),
                    cancelledBooking.getNumberOfSeats(),
                    cancelledBooking.getTotalFare());

        } catch (Exception emailEx) {
            logger.error(
                    "Cancellation email could not be sent",
                    emailEx);
        }

        return cancelledBooking;
    }

    @Override
    public boolean existsByScheduleId(Long scheduleId) {
        return bookingRepository.existsByScheduleId(scheduleId);
    }
}
