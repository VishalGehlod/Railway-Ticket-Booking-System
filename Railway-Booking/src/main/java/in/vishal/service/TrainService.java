package in.vishal.service;

import java.util.List;

import in.vishal.entity.Train;

public interface TrainService {

	 Train addTrain(Train train);

	    Train getTrainById(Long id);

	    List<Train> getAllTrains();

	    Train updateTrain(Long id, Train train);

	    void deleteTrain(Long id);
	    
	    List<Train> searchTrains(String source, String destination);
}
