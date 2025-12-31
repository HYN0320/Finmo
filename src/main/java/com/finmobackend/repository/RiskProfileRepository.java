package com.finmobackend.repository;
import com.finmobackend.domain.risk.RiskProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RiskProfileRepository extends JpaRepository<RiskProfile, Long> {}
