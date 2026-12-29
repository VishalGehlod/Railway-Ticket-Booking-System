package in.vishal.service;

import java.util.List;

import in.vishal.dto.BookingRequestDTO;
import in.vishal.entity.Booking;

public interface BookingService {

    Booking createBooking(BookingRequestDTO request);

    Booking getBookingById(Long id);

    Booking getBookingByPnr(String pnr);

    List<Booking> getAllBookings();

    List<Booking> getBookingsByUserId(Long userId);

    Booking cancelBooking(Long id);

    boolean existsByScheduleId(Long scheduleId);
}