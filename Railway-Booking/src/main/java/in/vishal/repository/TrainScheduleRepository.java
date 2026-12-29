package in.vishal.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.vishal.entity.TrainSchedule;

public interface TrainScheduleRepository extends JpaRepository<TrainSchedule, Long>
{   
List<TrainSchedule> findByJourneyDate(LocalDate journeyDate);

List<TrainSchedule> findByTrain_SourceIgnoreCaseAndTrain_DestinationIgnoreCaseAndJourneyDateAndAvailableSeatsGreaterThan(
        String source,
        String destination,
        LocalDate journeyDate,
        Integer availableSeats);

boolean existsByTrain_Id(Long trainId);

@Modifying
@Query("""
    UPDATE TrainSchedule s
    SET s.availableSeats = s.availableSeats - :seats
    WHERE s.id = :scheduleId
      AND s.availableSeats >= :seats
    """)
 int reserveSeats(
        @Param("scheduleId") Long scheduleId,
        @Param("seats") Integer seats);


@Modifying
@Query("""
    UPDATE TrainSchedule s
    SET s.availableSeats = s.availableSeats + :seats
    WHERE s.id = :scheduleId
    """)
 int releaseSeats(
        @Param("scheduleId") Long scheduleId,
        @Param("seats") Integer seats);

}
