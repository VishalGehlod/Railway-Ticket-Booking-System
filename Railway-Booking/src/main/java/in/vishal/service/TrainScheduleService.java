
package in.vishal.service;

import java.time.LocalDate;
import java.util.List;

import in.vishal.entity.TrainSchedule;

public interface TrainScheduleService {

    TrainSchedule addSchedule(TrainSchedule schedule);

    List<TrainSchedule> getSchedulesByDate(LocalDate journeyDate);

    List<TrainSchedule> searchSchedules(
            String source,
            String destination,
            LocalDate journeyDate);

    TrainSchedule getScheduleById(Long id);

    TrainSchedule updateSchedule(Long id, LocalDate journeyDate);

    boolean reserveSeats(Long scheduleId, Integer seats);

    boolean releaseSeats(Long scheduleId, Integer seats);

    List<TrainSchedule> getAllSchedules();
    
    void deleteSchedule(Long id);
}
