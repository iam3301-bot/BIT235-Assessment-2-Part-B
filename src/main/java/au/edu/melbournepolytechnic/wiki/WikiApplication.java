// Donghan Shi | Student ID: S1580675
// The root package lets Spring discover the controller, service and repository below it.
package au.edu.melbournepolytechnic.wiki;

// Import Spring Boot's launcher and its application configuration annotation.
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Enable auto-configuration and component scanning from this application class.
@SpringBootApplication
public class WikiApplication {

    // Java starts here. args contains any options supplied on the command line.
    public static void main(String[] args) {
        // Start the Spring context and embedded web server using this class as the entry point.
        SpringApplication.run(WikiApplication.class, args);
    }
}
