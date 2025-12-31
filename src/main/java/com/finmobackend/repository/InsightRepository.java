package com.finmobackend.repository;
import com.finmobackend.domain.insight.Insight;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InsightRepository extends JpaRepository<Insight, Long> {
    List<Insight> findByUser_UserId(Long userId);
}
