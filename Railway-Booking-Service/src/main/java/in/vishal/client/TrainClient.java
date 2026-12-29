package in.vishal.client;

import java.time.LocalDate;
import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import in.vishal.dto.ScheduleResponseDTO;
import in.vishal.dto.TrainResponseDTO;

@FeignClient(name = "train-service", url = "http://localhost:8080")
public interface TrainClient {


	@GetMapping("/api/users/{id}")
	java.util.Map<String, Object> getUserById(
	        @PathVariable("id") Long id);
	
	@PutMapping("/api/schedules/{id}/reserve")
	String reserveSeats(
	        @PathVariable("id") Long id,
	        @RequestParam("seats") Integer seats);


	@PutMapping("/api/schedules/{id}/release")
	String releaseSeats(
	        @PathVariable("id") Long id,
	        @RequestParam("seats") Integer seats);

	
		
    @GetMapping("/api/trains/{id}")
    TrainResponseDTO getTrainById(
            @PathVariable("id") Long id);

    @GetMapping("/api/schedules")
    List<ScheduleResponseDTO> getSchedulesByDate(
            @RequestParam("journeyDate") LocalDate journeyDate);
    
    @GetMapping("/api/schedules/{id}")
    ScheduleResponseDTO getScheduleById(
            @PathVariable("id") Long id);
}



