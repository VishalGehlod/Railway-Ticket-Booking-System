
package in.vishal.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class AdminController {

    private final RestClient restClient = RestClient.create();

    // Admin Dashboard
    @GetMapping("/admin/dashboard")
    public String dashboard(HttpSession session, Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        model.addAttribute(
                "adminName",
                session.getAttribute("USER_NAME")
        );

        return "admin/dashboard";
    }

    // Manage Trains
    @GetMapping("/admin/trains")
    public String manageTrains(HttpSession session, Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            List<Map<String, Object>> trains = restClient.get()
                    .uri("http://localhost:8080/api/trains")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            model.addAttribute("trains", trains);

        } catch (RestClientException e) {
            model.addAttribute("error", "Unable to load trains");
        }

        model.addAttribute(
                "adminName",
                session.getAttribute("USER_NAME")
        );

        return "admin/manage-trains";
    }

 // Manage Schedules
    @GetMapping("/admin/schedules")
    public String manageSchedules(HttpSession session, Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            List<Map<String, Object>> schedules = restClient.get()
                    .uri("http://localhost:8080/api/schedules/all")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            model.addAttribute("schedules", schedules);

        } catch (RestClientException e) {
            model.addAttribute("error", "Unable to load schedules");
        }

        model.addAttribute(
                "adminName",
                session.getAttribute("USER_NAME")
        );

        return "admin/manage-schedules";
    }
    
 // Show Add Schedule Form
    @GetMapping("/admin/schedules/new")
    public String showAddScheduleForm(
            HttpSession session,
            Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            List<Map<String, Object>> trains = restClient.get()
                    .uri("http://localhost:8080/api/trains")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            model.addAttribute("trains", trains);

        } catch (RestClientException e) {
            model.addAttribute("error", "Unable to load trains");
        }

        model.addAttribute(
                "adminName",
                session.getAttribute("USER_NAME")
        );

        return "admin/add-schedule";
    }
    

 // Show Edit Schedule Form
 @GetMapping("/admin/schedules/edit/{id}")
 public String showEditScheduleForm(
         @PathVariable Long id,
         HttpSession session,
         Model model) {

     String token = (String) session.getAttribute("JWT_TOKEN");
     String role = (String) session.getAttribute("USER_ROLE");

     if (token == null) {
         return "redirect:/login";
     }

     if (!"ADMIN".equalsIgnoreCase(role)) {
         return "redirect:/trains/search";
     }

     try {
         Map<String, Object> schedule = restClient.get()
                 .uri("http://localhost:8080/api/schedules/{id}", id)
                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                 .retrieve()
                 .body(new ParameterizedTypeReference<>() {});

         model.addAttribute("schedule", schedule);
         model.addAttribute(
                 "adminName",
                 session.getAttribute("USER_NAME")
         );

         return "admin/edit-schedule";

     } catch (RestClientException e) {
         return "redirect:/admin/schedules";
     }
 }

 // Update Existing Schedule
 @PostMapping("/admin/schedules/update/{id}")
 public String updateSchedule(
         @PathVariable Long id,
         @RequestParam LocalDate journeyDate,
         HttpSession session,
         RedirectAttributes redirectAttributes) {

     String token = (String) session.getAttribute("JWT_TOKEN");
     String role = (String) session.getAttribute("USER_ROLE");

     if (token == null) {
         return "redirect:/login";
     }

     if (!"ADMIN".equalsIgnoreCase(role)) {
         return "redirect:/trains/search";
     }

     try {
         Map<String, Object> scheduleData = Map.of(
                 "journeyDate", journeyDate.toString()
         );

         restClient.put()
                 .uri("http://localhost:8080/api/schedules/{id}", id)
                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                 .contentType(MediaType.APPLICATION_JSON)
                 .body(scheduleData)
                 .retrieve()
                 .body(Map.class);

         redirectAttributes.addFlashAttribute(
                 "success",
                 "Schedule updated successfully!"
         );

         return "redirect:/admin/schedules";

     } catch (RestClientException e) {
         redirectAttributes.addFlashAttribute(
                 "error",
                 "Unable to update schedule. Please check the journey date."
         );

         return "redirect:/admin/schedules/edit/" + id;
     }
 }

    
 // Create New Schedule
    @PostMapping("/admin/schedules/create")
    public String createSchedule(
            @RequestParam Long trainId,
            @RequestParam LocalDate journeyDate,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

    	System.out.println("========== CREATE SCHEDULE METHOD CALLED ==========");
    	
        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            Map<String, Object> trainData = Map.of(
                    "id", trainId
            );

            Map<String, Object> scheduleData = Map.of(
                    "train", trainData,
                    "journeyDate", journeyDate.toString()
            );

            restClient.post()
                    .uri("http://localhost:8080/api/schedules")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(scheduleData)
                    .retrieve()
                    .body(Map.class);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Schedule created successfully!"
            );

            return "redirect:/admin/schedules";

        } catch (RestClientException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to create schedule. Please check the selected train and journey date."
            );

            return "redirect:/admin/schedules/new";
        }
    }
    
    // Show Add Train Form
    @GetMapping("/admin/trains/new")
    public String showAddTrainForm(
            HttpSession session,
            Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        model.addAttribute(
                "adminName",
                session.getAttribute("USER_NAME")
        );

        return "admin/add-train";
    }

    // Create New Train
    @PostMapping("/admin/trains/create")
    public String createTrain(
            @RequestParam String trainNumber,
            @RequestParam String trainName,
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String departureTime,
            @RequestParam String arrivalTime,
            @RequestParam Integer totalSeats,
            @RequestParam Double fare,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            Map<String, Object> trainData = Map.of(
                    "trainNumber", trainNumber,
                    "trainName", trainName,
                    "source", source,
                    "destination", destination,
                    "departureTime", departureTime,
                    "arrivalTime", arrivalTime,
                    "totalSeats", totalSeats,
                    "fare", fare
            );

            restClient.post()
                    .uri("http://localhost:8080/api/trains")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(trainData)
                    .retrieve()
                    .body(Map.class);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Train added successfully!"
            );

            return "redirect:/admin/trains";

        } catch (RestClientException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to add train. Train number may already exist."
            );

            return "redirect:/admin/trains/new";
        }
    }

    // Show Edit Train Form
    @GetMapping("/admin/trains/edit/{id}")
    public String showEditTrainForm(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            Map<String, Object> train = restClient.get()
                    .uri("http://localhost:8080/api/trains/{id}", id)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            model.addAttribute("train", train);

            model.addAttribute(
                    "adminName",
                    session.getAttribute("USER_NAME")
            );

            return "admin/edit-train";

        } catch (RestClientException e) {
            return "redirect:/admin/trains";
        }
    }

    // Update Existing Train
    @PostMapping("/admin/trains/update/{id}")
    public String updateTrain(
            @PathVariable Long id,
            @RequestParam String trainNumber,
            @RequestParam String trainName,
            @RequestParam String source,
            @RequestParam String destination,
            @RequestParam String departureTime,
            @RequestParam String arrivalTime,
            @RequestParam Integer totalSeats,
            @RequestParam Double fare,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            Map<String, Object> trainData = Map.of(
                    "trainNumber", trainNumber,
                    "trainName", trainName,
                    "source", source,
                    "destination", destination,
                    "departureTime", departureTime,
                    "arrivalTime", arrivalTime,
                    "totalSeats", totalSeats,
                    "fare", fare
            );

            restClient.put()
                    .uri("http://localhost:8080/api/trains/{id}", id)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(trainData)
                    .retrieve()
                    .body(Map.class);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Train updated successfully!"
            );

            return "redirect:/admin/trains";

        } catch (RestClientException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to update train. Please check the details."
            );

            return "redirect:/admin/trains/edit/" + id;
        }
    }

    // Delete Train
    @PostMapping("/admin/trains/delete/{id}")
    public String deleteTrain(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            restClient.delete()
                    .uri("http://localhost:8080/api/trains/{id}", id)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .toBodilessEntity();

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Train deleted successfully!"
            );

        } catch (RestClientResponseException e) {

            String response = e.getResponseBodyAsString();

            if (e.getStatusCode().value() == 409
                    || (response != null
                    && response.contains("409 CONFLICT"))) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Cannot delete this train because schedules exist."
                );

            } else {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Unable to delete train. Status: "
                        + e.getStatusCode().value()
                );
            }

        } catch (RestClientException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Something went wrong while deleting train: "
                    + e.getMessage()
            );
        }

        return "redirect:/admin/trains";
    }
    

    // Delete Schedule
    @PostMapping("/admin/schedules/delete/{id}")
    public String deleteSchedule(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String token = (String) session.getAttribute("JWT_TOKEN");
        String role = (String) session.getAttribute("USER_ROLE");

        if (token == null) {
            return "redirect:/login";
        }

        if (!"ADMIN".equalsIgnoreCase(role)) {
            return "redirect:/trains/search";
        }

        try {
            // Check whether bookings exist for this schedule
            Boolean hasBookings = restClient.get()
                    .uri("http://localhost:8081/api/bookings/schedule/{scheduleId}/exists", id)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .body(Boolean.class);

            if (Boolean.TRUE.equals(hasBookings)) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Cannot delete this schedule because booking history exists."
                );

                return "redirect:/admin/schedules";
            }

            // Delete schedule if no bookings exist
            restClient.delete()
                    .uri("http://localhost:8080/api/schedules/{id}", id)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .toBodilessEntity();

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Schedule deleted successfully!"
            );

        } catch (RestClientResponseException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Unable to delete schedule. Status: "
                            + e.getStatusCode().value()
            );

        } catch (RestClientException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Something went wrong while deleting schedule: "
                            + e.getMessage()
            );
        }

        return "redirect:/admin/schedules";
    }

@GetMapping("/admin/users")
public String manageUsers(HttpSession session, Model model) {

    String token = (String) session.getAttribute("JWT_TOKEN");
    String role = (String) session.getAttribute("USER_ROLE");

    if (token == null) {
        return "redirect:/login";
    }

    if (!"ADMIN".equalsIgnoreCase(role)) {
        return "redirect:/trains/search";
    }

    try {
        List<Map<String, Object>> users = restClient.get()
                .uri("http://localhost:8080/api/users")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        model.addAttribute("users", users);
        model.addAttribute("adminName", session.getAttribute("USER_NAME"));

        return "admin/manage-users";

    } catch (RestClientException e) {
        model.addAttribute("error", "Unable to load users: " + e.getMessage());
        model.addAttribute("adminName", session.getAttribute("USER_NAME"));

        return "admin/manage-users";
    }
}


@GetMapping("/admin/bookings")
public String manageBookings(HttpSession session, Model model) {

    String token = (String) session.getAttribute("JWT_TOKEN");
    String role = (String) session.getAttribute("USER_ROLE");

    if (token == null) {
        return "redirect:/login";
    }

    if (!"ADMIN".equalsIgnoreCase(role)) {
        return "redirect:/trains/search";
    }

    try {
        List<Map<String, Object>> bookings = restClient.get()
                .uri("http://localhost:8081/api/bookings")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        model.addAttribute("bookings", bookings);
        model.addAttribute("adminName", session.getAttribute("USER_NAME"));

        return "admin/manage-bookings";

    } catch (RestClientException e) {
        model.addAttribute("error", "Unable to load bookings: " + e.getMessage());
        model.addAttribute("adminName", session.getAttribute("USER_NAME"));

        return "admin/manage-bookings";
    }
}


}
