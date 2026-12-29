package in.vishal.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.vishal.entity.Booking;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByPnr(String pnr);

    List<Booking> findByUserIdOrderByBookingDateDesc(Long userId);

    boolean existsByScheduleId(Long scheduleId);
}