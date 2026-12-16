package au.edu.melbournepolytechnic.wiki.model;

import jakarta.persistence.*;

@Entity
public class Article {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String title;
    @Column(nullable = false, length = 6000)
    private String body;
    // One required parent per article. The foreign key protects populated categories.
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    protected Article() {}

    public Article(String title, String body, Category category) {
        revise(title, body, category);
    }

    public void revise(String title, String body, Category category) {
        this.title = title;
        this.body = body;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public Category getCategory() { return category; }

    public String preview() {
        String text = body.strip().replaceAll("\\s+", " ");
        return text.length() > 145 ? text.substring(0, 144).stripTrailing() + "…" : text;
    }
}
