package au.edu.melbournepolytechnic.wiki.service;

import au.edu.melbournepolytechnic.wiki.model.Article;
import au.edu.melbournepolytechnic.wiki.model.Category;
import au.edu.melbournepolytechnic.wiki.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class WikiService {
    private final ArticleRepository articles;
    private final CategoryRepository categories;

    public WikiService(ArticleRepository articles, CategoryRepository categories) {
        this.articles = articles;
        this.categories = categories;
    }

    public List<Article> articles(String term) {
        String key = term.strip();
        return articles.findByTitleContainingIgnoreCaseOrBodyContainingIgnoreCaseOrderByIdDesc(key, key);
    }

    public List<Category> categories() {
        return categories.findAllByOrderByNameAsc();
    }

    public Article article(long id) {
        return articles.findById(id).orElseThrow(this::missing);
    }

    public Category category(long id) {
        return categories.findById(id).orElseThrow(this::missing);
    }

    public List<Article> inCategory(long id) {
        return articles.findByCategoryIdOrderByIdDesc(id);
    }

    @Transactional
    public void saveArticle(Long id, String title, String body, Long categoryId) {
        String heading = required(title, "Title", 100);
        String text = required(body, "Text", 6000);
        if (categoryId == null) {
            throw new InvalidEntry("Choose a category.");
        }
        Category parent = categories.findById(categoryId)
                .orElseThrow(() -> new InvalidEntry("Choose an existing category."));
        if (id == null) {
            articles.save(new Article(heading, text, parent));
        } else {
            // This entity is managed until commit, so JPA writes the changed fields.
            article(id).revise(heading, text, parent);
        }
    }

    @Transactional
    public void saveCategory(Long id, String name, String description) {
        String label = required(name, "Name", 50);
        String details = required(description, "Description", 220);
        if (categories.findByNameIgnoreCase(label).filter(c -> !c.getId().equals(id)).isPresent()) {
            throw new InvalidEntry("That category already exists.");
        }
        if (id == null) {
            categories.save(new Category(label, details));
        } else {
            category(id).revise(label, details);
        }
    }

    @Transactional
    public void deleteArticle(long id) {
        articles.delete(article(id));
    }

    @Transactional
    public void deleteCategory(long id) {
        if (articles.existsByCategoryId(id)) {
            throw new InvalidEntry("Move the articles first. This category is still in use.");
        }
        categories.delete(category(id));
    }

    // Validate at the service boundary as clients can submit forms without JavaScript.
    private String required(String value, String label, int max) {
        if (value == null || value.isBlank() || value.strip().length() > max) {
            throw new InvalidEntry(label + " must contain 1 to " + max + " characters.");
        }
        return value.strip();
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
