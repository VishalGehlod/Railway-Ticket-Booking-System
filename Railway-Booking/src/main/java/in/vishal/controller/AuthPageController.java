package in.vishal.controller;

import in.vishal.entity.User;
import in.vishal.security.JwtService;
import in.vishal.service.UserService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthPageController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthPageController(
            UserService userService,
            JwtService jwtService) {

        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        try {

            User user = userService.loginUser(email, password);

            String token = jwtService.generateToken(
                    user.getEmail(),
                    user.getRole()
            );

            session.setAttribute("JWT_TOKEN", token);
            session.setAttribute("USER_ID", user.getId());
            session.setAttribute("USER_NAME", user.getName());
            session.setAttribute("USER_EMAIL", user.getEmail());
            session.setAttribute("USER_ROLE", user.getRole());

            // Redirect according to user role
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                return "redirect:/admin/dashboard";
            }

            return "redirect:/trains/search";

        } catch (RuntimeException e) {

            model.addAttribute("error", "Invalid email or password");
            return "user/login";
        }
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String password,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPhone(phone);
            user.setPassword(password);

            userService.registerUser(user);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Registration successful! Please login."
            );

            return "redirect:/login";

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    "Email or phone number is already registered."
            );

            return "user/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }
}