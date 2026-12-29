
package in.vishal.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import in.vishal.entity.Train;
import in.vishal.repository.TrainRepository;
import in.vishal.repository.TrainScheduleRepository;
import in.vishal.service.TrainService;

@Service
public class TrainServiceImpl implements TrainService {

    private final TrainRepository trainRepository;
    private final TrainScheduleRepository scheduleRepository;

    public TrainServiceImpl(
            TrainRepository trainRepository,
            TrainScheduleRepository scheduleRepository) {

        this.trainRepository = trainRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @Override
    public Train addTrain(Train train) {

        train.setAvailableSeats(train.getTotalSeats());

        return trainRepository.save(train);
    }
    @Override
    public Train getTrainById(Long id) {

        return trainRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Train not found with id: " + id));
    }

    @Override
    public List<Train> getAllTrains() {
        return trainRepository.findAll();
    }


@Override
public Train updateTrain(Long id, Train train) {

    Train existingTrain = trainRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException(
                            "Train not found with id: " + id));

    if (train.getTotalSeats() == null || train.getTotalSeats() <= 0) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Total seats must be greater than zero");
    }

    // Calculate already booked seats
    int bookedSeats = existingTrain.getTotalSeats()
            - existingTrain.getAvailableSeats();

    // New total seats cannot be less than already booked seats
    if (train.getTotalSeats() < bookedSeats) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Total seats cannot be less than already booked seats: "
                        + bookedSeats);
    }

    existingTrain.setTrainNumber(train.getTrainNumber());
    existingTrain.setTrainName(train.getTrainName());
    existingTrain.setSource(train.getSource());
    existingTrain.setDestination(train.getDestination());
    existingTrain.setDepartureTime(train.getDepartureTime());
    existingTrain.setArrivalTime(train.getArrivalTime());

    existingTrain.setTotalSeats(train.getTotalSeats());

    // Preserve already booked seats
    existingTrain.setAvailableSeats(
            train.getTotalSeats() - bookedSeats);

    existingTrain.setFare(train.getFare());

    return trainRepository.save(existingTrain);
}


    @Override
    public void deleteTrain(Long id) {

        Train train = trainRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Train not found with id: " + id));

        if (scheduleRepository.existsByTrain_Id(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete train because schedules exist");
        }

        trainRepository.delete(train);
    }

    @Override
    public List<Train> searchTrains(
            String source,
            String destination) {

        return trainRepository
                .findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        source,
                        destination);
    }
}
