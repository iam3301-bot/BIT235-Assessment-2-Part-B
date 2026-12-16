package au.edu.melbournepolytechnic.wiki.service;

import au.edu.melbournepolytechnic.wiki.repository.AdministratorRepository;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {
    private final AdministratorRepository accounts;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

    public AuthenticationService(AdministratorRepository accounts) {
        this.accounts = accounts;
    }

    public boolean authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            return false;
        }
        // BCrypt reads the salt from the stored digest. The submitted secret never enters the session.
        return accounts.findById(username)
                .map(admin -> passwords.matches(password, admin.getPasswordHash()))
                .orElse(false);
    }
}
