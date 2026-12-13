package com.fixittogether.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.fixittogether.entity.Tutorial;

// Spring writes the SQL for these two methods just by reading their names:
// "title contains the text (ignoring capitals), newest first"
public interface TutorialRepository extends JpaRepository<Tutorial, Long> {

    List<Tutorial> findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(String title);

    List<Tutorial> findByTitleContainingIgnoreCaseAndCategoryIdOrderByCreatedAtDesc(String title, Long categoryId);

    // The 3 newest tutorials (shown as "featured" on the dashboard)
    List<Tutorial> findTop3ByOrderByCreatedAtDesc();

    long countByUserId(Long userId);

    // For each category: id, name and how many tutorials it has (most popular first)
    @Query("select c.id, c.name, count(t) from Tutorial t join t.category c "
         + "group by c.id, c.name order by count(t) desc, c.name")
    List<Object[]> countByCategory();

    long countByCategoryId(Long categoryId);
}
