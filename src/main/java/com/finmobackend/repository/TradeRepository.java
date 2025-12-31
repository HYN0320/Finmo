package com.finmobackend.repository;
import com.finmobackend.domain.trade.Trade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findByUser_UserId(Long userId);
    List<Trade> findByAsset_Id(Long assetId);
    void deleteByUser_UserId(Long userId);

    List<Trade> findByUser_UserIdAndTradedAtAfter(Long userId, LocalDateTime date);
}
