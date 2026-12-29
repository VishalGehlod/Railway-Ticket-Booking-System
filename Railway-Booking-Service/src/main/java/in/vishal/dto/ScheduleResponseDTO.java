package in.vishal.dto;

import java.time.LocalDate;

public class ScheduleResponseDTO {

    private Long id;
    private TrainResponseDTO train;
    private LocalDate journeyDate;
    private Integer availableSeats;

    public ScheduleResponseDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TrainResponseDTO getTrain() {
        return train;
    }

    public void setTrain(TrainResponseDTO train) {
        this.train = train;
    }

    public LocalDate getJourneyDate() {
        return journeyDate;
    }

    public void setJourneyDate(LocalDate journeyDate) {
        this.journeyDate = journeyDate;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }
}