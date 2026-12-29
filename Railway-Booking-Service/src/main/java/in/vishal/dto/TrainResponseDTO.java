package in.vishal.dto;

public class TrainResponseDTO {

	 private Long id;
	    private String trainNumber;
	    private String trainName;
	    private String source;
	    private String destination;
	    private String departureTime;
	    private String arrivalTime;
	    private Integer totalSeats;
	    private Integer availableSeats;
	    private Double fare;

	    public TrainResponseDTO() {
	    }

	    public Long getId() {
	        return id;
	    }

	    public void setId(Long id) {
	        this.id = id;
	    }

	    public String getTrainNumber() {
	        return trainNumber;
	    }

	    public void setTrainNumber(String trainNumber) {
	        this.trainNumber = trainNumber;
	    }

	    public String getTrainName() {
	        return trainName;
	    }

	    public void setTrainName(String trainName) {
	        this.trainName = trainName;
	    }

	    public String getSource() {
	        return source;
	    }

	    public void setSource(String source) {
	        this.source = source;
	    }

	    public String getDestination() {
	        return destination;
	    }

	    public void setDestination(String destination) {
	        this.destination = destination;
	    }

	    public String getDepartureTime() {
	        return departureTime;
	    }

	    public void setDepartureTime(String departureTime) {
	        this.departureTime = departureTime;
	    }

	    public String getArrivalTime() {
	        return arrivalTime;
	    }

	    public void setArrivalTime(String arrivalTime) {
	        this.arrivalTime = arrivalTime;
	    }

	    public Integer getTotalSeats() {
	        return totalSeats;
	    }

	    public void setTotalSeats(Integer totalSeats) {
	        this.totalSeats = totalSeats;
	    }

	    public Integer getAvailableSeats() {
	        return availableSeats;
	    }

	    public void setAvailableSeats(Integer availableSeats) {
	        this.availableSeats = availableSeats;
	    }

	    public Double getFare() {
	        return fare;
	    }

	    public void setFare(Double fare) {
	        this.fare = fare;
	    }
	
	
}
