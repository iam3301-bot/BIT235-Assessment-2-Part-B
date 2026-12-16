package au.edu.melbournepolytechnic.wiki.model;

import jakarta.persistence.*;

@Entity
public class Admin {
    @Id
    @Column(length = 40)
    private String username;
    @Column(nullable = false, length = 60)
    private String passwordHash;

    protected Admin() {}

    public String getPasswordHash() { return passwordHash; }
}
