package com.finmobackend.repository;

import com.finmobackend.domain.asset.Asset;
import com.finmobackend.util.SecurityUtil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    List<Asset> findByUser_UserId(Long userId);

    // 실시간 시세 업데이트
    List<Asset> findBySymbol(String symbol);

    void deleteByUser_UserId(Long userId);

    // 중복 생성 방지
    boolean existsByUser_UserIdAndSymbol(Long userId, String symbol);

    @Query("SELECT DISTINCT a FROM Asset a")
    List<Asset> findAllDistinctSymbols();

    boolean existsByUser_UserId(Long userId);
}
