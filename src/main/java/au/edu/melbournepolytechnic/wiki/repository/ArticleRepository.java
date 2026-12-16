package au.edu.melbournepolytechnic.wiki.repository;

import au.edu.melbournepolytechnic.wiki.model.Article;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    @EntityGraph(attributePaths = "category")
    List<Article> findByTitleContainingIgnoreCaseOrBodyContainingIgnoreCaseOrderByIdDesc(String title, String body);
    List<Article> findByCategoryIdOrderByIdDesc(long categoryId);
    boolean existsByCategoryId(long categoryId);
}
