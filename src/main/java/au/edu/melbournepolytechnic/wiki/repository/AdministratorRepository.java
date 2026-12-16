package au.edu.melbournepolytechnic.wiki.repository;

import au.edu.melbournepolytechnic.wiki.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministratorRepository extends JpaRepository<Admin, String> {
}
