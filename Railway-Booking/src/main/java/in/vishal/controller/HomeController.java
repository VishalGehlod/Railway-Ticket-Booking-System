package in.vishal.controller;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Map;
import in.vishal.entity.TrainSchedule;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final RestClient restClient = RestClient.create();

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login(HttpSession session) {
        if (session.getAttribute("JWT_TOKEN") != null) {
            return "redirect:/trains/search";
        }
        return "user/login";
    }

    @GetMapping("/register")
    public String register(HttpSession session) {
        if (session.getAttribute("JWT_TOKEN") != null) {
            return "redirect:/trains/search";
        }
        return "user/register";
    }

    @GetMapping("/trains/search")
    public String searchTrains(HttpSession session) {
        if (session.getAttribute("JWT_TOKEN") == null) {
            return "redirect:/login";
        }
        return "user/search-trains";
    }

    @GetMapping("/trains/results")
    public String searchResults(
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String journeyDate,
            HttpSession session,
            Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");

        if (token == null) {
            return "redirect:/login";
        }

        try {
            List<TrainSchedule> schedules = restClient.get()
                    .uri("http://localhost:8080/api/schedules/search"
                            + "?source={source}"
                            + "&destination={destination}"
                            + "&journeyDate={journeyDate}",
                            source, destination, journeyDate)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<TrainSchedule>>() {});

            model.addAttribute("schedules", schedules);
            model.addAttribute("source", source);
            model.addAttribute("destination", destination);
            model.addAttribute("journeyDate", journeyDate);

        } catch (RestClientException e) {
            model.addAttribute("error",
                    "Unable to search trains. Please try again.");
        }

        return "user/search-results";
    }

    @GetMapping("/bookings/new")
    public String booking(
            @RequestParam Long scheduleId,
            HttpSession session,
            Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");

        if (token == null) {
            return "redirect:/login";
        }

        try {
            TrainSchedule schedule = restClient.get()
                    .uri("http://localhost:8080/api/schedules/{id}", scheduleId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(TrainSchedule.class);

            model.addAttribute("schedule", schedule);

        } catch (RestClientException e) {
            model.addAttribute("error",
                    "Unable to load train details. Please try again.");
            return "user/booking";
        }

        return "user/booking";
    }
    

@PostMapping("/bookings/create")
public String createBooking(
        @RequestParam Long scheduleId,
        @RequestParam Integer numberOfSeats,
        HttpSession session,
        RedirectAttributes redirectAttributes) {

    String token = (String) session.getAttribute("JWT_TOKEN");
    Long userId = (Long) session.getAttribute("USER_ID");

    if (token == null || userId == null) {
        return "redirect:/login";
    }

    try {
        Map<String, Object> request = Map.of(
                "userId", userId,
                "scheduleId", scheduleId,
                "numberOfSeats", numberOfSeats
        );

        Map<String, Object> booking = restClient.post()
                .uri("http://localhost:8081/api/bookings")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        redirectAttributes.addFlashAttribute("booking", booking);

        return "redirect:/bookings/confirmation";

    } catch (RestClientException e) {

        redirectAttributes.addFlashAttribute(
                "error",
                "Booking failed. Please check seat availability and try again."
        );

        return "redirect:/bookings/new?scheduleId=" + scheduleId;
    }
}

@GetMapping("/bookings/confirmation")
public String bookingConfirmation(HttpSession session) {

    if (session.getAttribute("JWT_TOKEN") == null) {
        return "redirect:/login";
    }

    return "user/booking-confirmation";
}


@GetMapping("/bookings/my")
public String myBookings(HttpSession session, Model model) {

    String token = (String) session.getAttribute("JWT_TOKEN");
    Long userId = (Long) session.getAttribute("USER_ID");

    if (token == null || userId == null) {
        return "redirect:/login";
    }

    try {
        List<Map<String, Object>> bookings = restClient.get()
                .uri("http://localhost:8081/api/bookings/user/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        model.addAttribute("bookings", bookings);

    } catch (RestClientException e) {
        model.addAttribute("error",
                "Unable to load your bookings. Please try again.");
    }

    return "user/my-bookings";
}

@PostMapping("/bookings/{id}/cancel")
public String cancelBooking(
        @org.springframework.web.bind.annotation.PathVariable Long id,
        HttpSession session,
        RedirectAttributes redirectAttributes) {

    String token = (String) session.getAttribute("JWT_TOKEN");

    if (token == null) {
        return "redirect:/login";
    }

    try {
        restClient.put()
                .uri("http://localhost:8081/api/bookings/{id}/cancel", id)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .toBodilessEntity();

        redirectAttributes.addFlashAttribute(
                "success", "Ticket cancelled successfully!");

    } catch (RestClientException e) {
        redirectAttributes.addFlashAttribute(
                "error", "Unable to cancel ticket. Please try again.");
    }

    return "redirect:/bookings/my";
}

@GetMapping("/pnr")
public String pnrDetails(
        @RequestParam(required = false) String pnr,
        HttpSession session,
        Model model) {

    String token = (String) session.getAttribute("JWT_TOKEN");

    if (token == null) {
        return "redirect:/login";
    }

    if (pnr == null || pnr.trim().isEmpty()) {
        return "user/pnr-details";
    }

    try {
        Map<String, Object> booking = restClient.get()
                .uri("http://localhost:8081/api/bookings/pnr/{pnr}", pnr.trim())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        model.addAttribute("booking", booking);
        model.addAttribute("pnr", pnr.trim());

    } catch (RestClientException e) {
        model.addAttribute("error",
                "Booking not found. Please check your PNR number.");
        model.addAttribute("pnr", pnr.trim());
    }

    return "user/pnr-details";
}
}