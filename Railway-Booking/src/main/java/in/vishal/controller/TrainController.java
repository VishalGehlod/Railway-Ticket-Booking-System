package in.vishal.controller;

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

import in.vishal.entity.Train;
import in.vishal.service.TrainService;

@RestController
@RequestMapping("/api/trains")
public class TrainController {

	private final TrainService trainService;

    public TrainController(TrainService trainService) {
        this.trainService = trainService;
    }

    // Add Train
    @PostMapping
    public ResponseEntity<Train> addTrain(@RequestBody Train train) {

        Train savedTrain = trainService.addTrain(train);

        return ResponseEntity.ok(savedTrain);
    }

    // Get Train by ID
    @GetMapping("/{id}")
    public ResponseEntity<Train> getTrainById(@PathVariable Long id) {

        Train train = trainService.getTrainById(id);

        return ResponseEntity.ok(train);
    }

    // Get All Trains
    @GetMapping
    public ResponseEntity<List<Train>> getAllTrains() {

        List<Train> trains = trainService.getAllTrains();

        return ResponseEntity.ok(trains);
    }

    // Update Train
    @PutMapping("/{id}")
    public ResponseEntity<Train> updateTrain(
            @PathVariable Long id,
            @RequestBody Train train) {

        Train updatedTrain = trainService.updateTrain(id, train);

        return ResponseEntity.ok(updatedTrain);
    }

    // Delete Train
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTrain(@PathVariable Long id) {

        trainService.deleteTrain(id);

        return ResponseEntity.ok("Train deleted successfully");
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Train>> searchTrains(
            @RequestParam String source,
            @RequestParam String destination) {

        List<Train> trains =
                trainService.searchTrains(source, destination);

        return ResponseEntity.ok(trains);
    }
}
