package in.vishal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class RailwayBookingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(RailwayBookingServiceApplication.class, args);
	}

}
