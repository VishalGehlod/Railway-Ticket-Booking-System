
package in.vishal.service.impl;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import in.vishal.entity.Train;
import in.vishal.entity.TrainSchedule;
import in.vishal.repository.TrainScheduleRepository;
import in.vishal.service.TrainScheduleService;
import in.vishal.service.TrainService;

@Service
public class TrainScheduleServiceImpl implements TrainScheduleService {

    private final TrainScheduleRepository scheduleRepository;
    private final TrainService trainService;

    public TrainScheduleServiceImpl(
            TrainScheduleRepository scheduleRepository,
            TrainService trainService) {

        this.scheduleRepository = scheduleRepository;
        this.trainService = trainService;
    }

    @Override
    public TrainSchedule addSchedule(TrainSchedule schedule) {

        if (schedule.getTrain() == null
                || schedule.getTrain().getId() == null) {

            throw new IllegalArgumentException(
                    "Train ID is required");
        }

        if (schedule.getJourneyDate() == null) {

            throw new IllegalArgumentException(
                    "Journey date is required");
        }

        Train train = trainService.getTrainById(
                schedule.getTrain().getId());

        schedule.setTrain(train);

        schedule.setAvailableSeats(train.getTotalSeats());

        return scheduleRepository.save(schedule);
    }

    @Override
    public List<TrainSchedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }
    
    @Override
    public List<TrainSchedule> getSchedulesByDate(LocalDate journeyDate) {
        return scheduleRepository.findByJourneyDate(journeyDate);
    }

    @Override
    public List<TrainSchedule> searchSchedules(
            String source,
            String destination,
            LocalDate journeyDate) {

        return scheduleRepository
                .findByTrain_SourceIgnoreCaseAndTrain_DestinationIgnoreCaseAndJourneyDateAndAvailableSeatsGreaterThan(
                        source,
                        destination,
                        journeyDate,
                        0);
    }

    @Override
    public TrainSchedule getScheduleById(Long id) {

        return scheduleRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Schedule not found " + id));
    }

    @Override
    public TrainSchedule updateSchedule(Long id, LocalDate journeyDate) {

        if (journeyDate == null) {
            throw new IllegalArgumentException(
                    "Journey date is required");
        }

        TrainSchedule schedule = getScheduleById(id);

        schedule.setJourneyDate(journeyDate);

        return scheduleRepository.save(schedule);
    }
    
    @Override
    @Transactional
    public boolean reserveSeats(Long scheduleId, Integer seats) {

        if (scheduleId == null || seats == null || seats <= 0) {
            throw new IllegalArgumentException(
                    "Number of seats must be greater than zero");
        }

        int updatedRows =
                scheduleRepository.reserveSeats(scheduleId, seats);

        return updatedRows == 1;
    }

    @Override
    @Transactional
    public boolean releaseSeats(Long scheduleId, Integer seats) {

        if (seats == null || seats <= 0) {
            throw new IllegalArgumentException(
                    "Number of seats must be greater than zero");
        }

        int updatedRows =
                scheduleRepository.releaseSeats(scheduleId, seats);

        return updatedRows == 1;
    }
    
    @Override
    public void deleteSchedule(Long id) {

        TrainSchedule schedule = getScheduleById(id);

        scheduleRepository.delete(schedule);
    }
    
}
