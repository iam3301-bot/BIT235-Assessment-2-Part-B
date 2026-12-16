package au.edu.melbournepolytechnic.wiki.controller;

import au.edu.melbournepolytechnic.wiki.service.AuthenticationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {
    private final AuthenticationService authenticationService;

    public LoginController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String submitLogin(@RequestParam(required = false) String username,
                              @RequestParam(required = false) String password,
                              HttpServletRequest request, Model model) {
        HttpSession session = request.getSession();
        session.removeAttribute(SessionGuard.USER);
        if (!authenticationService.authenticate(username, password)) {
            model.addAttribute("errorMessage", "The username or password is incorrect.");
            return "login";
        }
        // Replace the anonymous session so the old session ID cannot be reused.
        session.invalidate();
        request.getSession(true).setAttribute(SessionGuard.USER, username);
        return "redirect:/admin";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
