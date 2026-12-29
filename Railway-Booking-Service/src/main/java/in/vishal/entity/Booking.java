package in.vishal.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "bookings")
public class Booking {
	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(unique = true, nullable = false)
	    private String pnr;

	    @Column(nullable = false)
	    private Long userId;

	    @Column(nullable = false)
	    private Long scheduleId;

	    @Column(nullable = false)
	    private Long trainId;

	    @Column(nullable = false)
	    private Integer numberOfSeats;

	    @Column(nullable = false)
	    private Double totalFare;

	    @Column(nullable = false)
	    private LocalDateTime bookingDate;

	    @Column(nullable = false)
	    private String status;

	    public Booking() {
	    }

	    public Long getId() {
	        return id;
	    }

	    public void setId(Long id) {
	        this.id = id;
	    }

	    public String getPnr() {
	        return pnr;
	    }

	    public void setPnr(String pnr) {
	        this.pnr = pnr;
	    }

	    public Long getUserId() {
	        return userId;
	    }

	    public void setUserId(Long userId) {
	        this.userId = userId;
	    }

	    public Long getScheduleId() {
	        return scheduleId;
	    }

	    public void setScheduleId(Long scheduleId) {
	        this.scheduleId = scheduleId;
	    }

	    public Long getTrainId() {
	        return trainId;
	    }

	    public void setTrainId(Long trainId) {
	        this.trainId = trainId;
	    }

	    public Integer getNumberOfSeats() {
	        return numberOfSeats;
	    }

	    public void setNumberOfSeats(Integer numberOfSeats) {
	        this.numberOfSeats = numberOfSeats;
	    }

	    public Double getTotalFare() {
	        return totalFare;
	    }

	    public void setTotalFare(Double totalFare) {
	        this.totalFare = totalFare;
	    }

	    public LocalDateTime getBookingDate() {
	        return bookingDate;
	    }

	    public void setBookingDate(LocalDateTime bookingDate) {
	        this.bookingDate = bookingDate;
	    }

	    public String getStatus() {
	        return status;
	    }

	    public void setStatus(String status) {
	        this.status = status;
	    }

}
