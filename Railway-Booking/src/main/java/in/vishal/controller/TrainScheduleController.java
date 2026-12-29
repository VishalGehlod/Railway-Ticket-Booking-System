package in.vishal.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import in.vishal.entity.TrainSchedule;
import in.vishal.service.TrainScheduleService;

@RestController
@RequestMapping("/api/schedules")
public class TrainScheduleController {

	private final TrainScheduleService scheduleService;

    public TrainScheduleController(
            TrainScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping
    public ResponseEntity<TrainSchedule> addSchedule(
            @RequestBody TrainSchedule schedule) {

        return ResponseEntity.ok(
                scheduleService.addSchedule(schedule)
        );
    }

    @GetMapping
    public ResponseEntity<List<TrainSchedule>> getSchedulesByDate(
            @RequestParam LocalDate journeyDate) {

        return ResponseEntity.ok(
                scheduleService.getSchedulesByDate(journeyDate)
        );
    }
    
    @GetMapping("/all")
    public ResponseEntity<List<TrainSchedule>> getAllSchedules() {
        return ResponseEntity.ok(scheduleService.getAllSchedules());
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<TrainSchedule>> searchSchedules(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam LocalDate journeyDate) {

        return ResponseEntity.ok(
                scheduleService.searchSchedules(
                        source,
                        destination,
                        journeyDate)
        );
    }
	

    @GetMapping("/{id}")
    public ResponseEntity<TrainSchedule> getScheduleById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                scheduleService.getScheduleById(id));	
    }
   
    @PutMapping("/{id}")
    public ResponseEntity<TrainSchedule> updateSchedule(
            @PathVariable Long id,
            @RequestBody TrainSchedule schedule) {

        return ResponseEntity.ok(
                scheduleService.updateSchedule(
                        id,
                        schedule.getJourneyDate())
        );
    }
   
    @PutMapping("/{id}/reserve")
    public ResponseEntity<String> reserveSeats(
            @PathVariable Long id,
            @RequestParam Integer seats) {

        boolean reserved = scheduleService.reserveSeats(id, seats);

        if (!reserved) {
            return ResponseEntity.badRequest()
                    .body("Schedule not found or insufficient seats");
        }
        return ResponseEntity.ok("Seats reserved successfully");
    }
    
    @PutMapping("/{id}/release")
    public ResponseEntity<String> releaseSeats(
            @PathVariable Long id,
            @RequestParam Integer seats) {

        boolean released = scheduleService.releaseSeats(id, seats);

        if (!released) {
            return ResponseEntity.badRequest()
                    .body("Schedule not found");
        }

        return ResponseEntity.ok("Seats released successfully");
    }
   
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSchedule(
            @PathVariable Long id) {

        scheduleService.deleteSchedule(id);

        return ResponseEntity.ok("Schedule deleted successfully");
    }
 }
