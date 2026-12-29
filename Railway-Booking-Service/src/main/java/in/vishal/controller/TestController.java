package in.vishal.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.vishal.client.TrainClient;
import in.vishal.dto.ScheduleResponseDTO;
import in.vishal.dto.TrainResponseDTO;

@RestController
@RequestMapping("/api/test")
public class TestController {
	
	 private final TrainClient trainClient;

	    public TestController(TrainClient trainClient) {
	        this.trainClient = trainClient;
	    }

	    @GetMapping("/train/{id}")
	    public TrainResponseDTO getTrain(@PathVariable Long id) {

	        return trainClient.getTrainById(id);
	    }
	    @GetMapping("/schedules")
	    public List<ScheduleResponseDTO> getSchedules(
	            @RequestParam LocalDate journeyDate) {

	        return trainClient.getSchedulesByDate(journeyDate);
	    }
	    
	   
	    @GetMapping("/schedule/{id}")
	    public ResponseEntity<ScheduleResponseDTO> getScheduleById(
	            @PathVariable Long id) {

	        return ResponseEntity.ok(trainClient.getScheduleById(id));
	    }
	    

}
