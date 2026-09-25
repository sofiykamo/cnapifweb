package ua.cnapif.cnapifweb.repo;

import ua.cnapif.cnapifweb.domain.NewsItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface NewsItemRepository extends JpaRepository<NewsItem, Long> {
    Optional<NewsItem> findBySlug(String slug);
    List<NewsItem> findByPublishedTrueOrderByPublishedAtDesc();
    List<NewsItem> findTop3ByPublishedTrueOrderByPublishedAtDesc();
}