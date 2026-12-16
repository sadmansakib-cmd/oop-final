package com.corporate.repository;

import com.corporate.model.News;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Demonstrates: Spring Data JPA repository interface with custom JPQL search queries. */
public interface NewsRepository extends JpaRepository<News, Long> {

    List<News> findByPublishedTrueOrderByPublishedAtDesc();

    List<News> findAllByOrderByCreatedAtDesc();

    @Query("""
            SELECT n FROM News n
            WHERE n.published = true
              AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY n.publishedAt DESC
            """)
    List<News> searchPublishedByKeyword(@Param("keyword") String keyword);

    @Query("""
            SELECT n FROM News n
            WHERE n.published = true
              AND LOWER(n.category) = LOWER(:category)
              AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY n.publishedAt DESC
            """)
    List<News> searchPublishedByKeywordAndCategory(
            @Param("keyword") String keyword,
            @Param("category") String category);
}
