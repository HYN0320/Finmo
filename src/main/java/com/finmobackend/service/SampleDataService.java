package com.finmobackend.service;

import com.finmobackend.domain.asset.Asset;
import com.finmobackend.domain.expense.Expense;
import com.finmobackend.domain.trade.Trade;
import com.finmobackend.domain.user.User;
import com.finmobackend.repository.*;
import com.finmobackend.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class SampleDataService {

    private final UserRepository userRepository;
    private final AssetRepository assetRepository;
    private final TradeRepository tradeRepository;
    private final ExpenseRepository expenseRepository;
    private final SecurityUtil securityUtil;

    private final Random rand = new Random();

    private static final String[][] KR = {
            {"삼성전자", "005930.KS", "STOCK", "72000"},
            {"카카오", "035720.KS", "STOCK", "48000"},
            {"NAVER", "035420.KS", "STOCK", "190000"},
            {"현대차", "005380.KS", "STOCK", "207000"},
            {"LG화학", "051910.KS", "STOCK", "489000"},
            {"SK하이닉스", "000660.KS", "STOCK", "132500"},
            {"셀트리온", "068270.KS", "STOCK", "158000"},
            {"삼성물산", "028260.KS", "STOCK", "121000"},
            {"기아", "000270.KS", "STOCK", "95600"},
            {"LG", "003550.KS", "STOCK", "74700"}
    };

    private static final String[][] US = {
            {"Apple", "AAPL", "STOCK", "230"},
            {"NVIDIA", "NVDA", "STOCK", "120"},
            {"Tesla", "TSLA", "STOCK", "245"},
            {"Amazon", "AMZN", "STOCK", "182"},
            {"Google", "GOOGL", "STOCK", "170"},
            {"Microsoft", "MSFT", "STOCK", "415"},
            {"Meta", "META", "STOCK", "498"},
            {"Netflix", "NFLX","STOCK", "585"},
            {"Adobe", "ADBE","STOCK", "503"},
            {"Intel", "INTC","STOCK", "42"}
    };

    private static final String[][] CRYPTO = {
            {"Bitcoin", "BTC", "CRYPTO", "103000000"},
            {"Ethereum", "ETH", "CRYPTO", "5300000"},
            {"Ripple", "XRP", "CRYPTO", "880"},
            {"Solana", "SOL", "CRYPTO", "180000"},
            {"Polygon", "MATIC", "CRYPTO", "1400"},
            {"Cardano", "ADA", "CRYPTO", "650"},
            {"Polkadot", "DOT", "CRYPTO", "10000"},
            {"Avalanche", "AVAX", "CRYPTO", "54000"},
            {"Chainlink", "LINK", "CRYPTO", "22000"},
            {"Cosmos", "ATOM", "CRYPTO", "11500"}
    };

    public void generateSampleData() {
        Long userId = securityUtil.getLoginUserId();
        User user = userRepository.findById(userId).orElseThrow();

        // 기존 데이터 삭제
        tradeRepository.deleteByUser_UserId(userId);
        expenseRepository.deleteByUser_UserId(userId);
        assetRepository.deleteByUser_UserId(userId);

        List<String[]> pool = new ArrayList<>();
        Collections.addAll(pool, KR);
        Collections.addAll(pool, US);
        Collections.addAll(pool, CRYPTO);

        Collections.shuffle(pool);
        List<String[]> selected = pool.subList(0, rand.nextInt(8) + 8); // 8~15개 랜덤 선택

        for (String[] row : selected) {
            createAsset(user, row);
        }

        generateExpenses(user);
    }

    private void createAsset(User user, String[] row) {
        String name = row[0];
        String symbol = row[1];
        String type = row[2];
        double basePrice = Double.parseDouble(row[3]);

        // market 구분
        String market = type.equals("CRYPTO")
                ? "CRYPTO"
                : (symbol.endsWith(".KS") ? "KR" : "US");

        Asset asset = Asset.builder()
                .user(user)
                .name(name)
                .symbol(symbol)
                .type(type)
                .market(market)
                .quantity(0.0)
                .avgPrice(0.0)
                .currentPrice(0.0)
                .updatedAt(LocalDateTime.now())
                .build();

        assetRepository.save(asset);
        generateTrades(asset, basePrice);
    }

    private void generateTrades(Asset asset, double basePrice) {

        int tradeCount = rand.nextInt(3, 8);
        double totalCost = 0.0;
        double totalQty = 0.0;

        for (int i = 0; i < tradeCount; i++) {

            // 가격 변동 제한 (0.7 ~ 1.3배)
            double multiplier = 0.7 + rand.nextDouble() * 0.6;
            double tradePrice = basePrice * multiplier;

            double qty = generateQuantity(asset.getType(), asset.getSymbol());

            totalCost += tradePrice * qty;
            totalQty += qty;

            tradeRepository.save(
                    Trade.builder()
                            .asset(asset)
                            .user(asset.getUser())
                            .type("BUY")
                            .price(Math.round(tradePrice * 100) / 100.0)
                            .quantity(Math.round(qty * 10000) / 10000.0)
                            .tradedAt(LocalDateTime.now().minusDays(rand.nextInt(600)))
                            .build()
            );
        }

        if (totalQty < 0.0001) {
            assetRepository.delete(asset);
            return;
        }

        double avgPrice = totalCost / totalQty;

        // 현재가: 평균단가 기준 -40% ~ +60%
        double currentPrice = avgPrice * (0.6 + rand.nextDouble() * 1.0);

        asset.setQuantity(Math.round(totalQty * 10000) / 10000.0);
        asset.setAvgPrice(Math.round(avgPrice * 100) / 100.0);
        asset.setCurrentPrice(Math.round(currentPrice * 100) / 100.0);
        asset.setUpdatedAt(LocalDateTime.now());

        assetRepository.save(asset);
    }

    private double generateQuantity(String type, String symbol) {
        return switch (type) {
            case "STOCK" -> rand.nextInt(5) + 1;
            case "CRYPTO" -> switch (symbol) {
                case "BTC" -> 0.001 + rand.nextDouble() * 0.1;
                case "ETH" -> 0.01 + rand.nextDouble() * 1.0;
                default -> 5 + rand.nextDouble() * 50;
            };
            default -> 1.0;
        };
    }

    private void generateExpenses(User user) {
        String[] categories = {"식비", "교통", "쇼핑", "문화/취미", "주거/관리", "기타"};

        for (int m = 0; m < 3; m++) {
            YearMonth month = YearMonth.now().minusMonths(m);
            int days = month.lengthOfMonth();

            for (int i = 0; i < 25; i++) {
                LocalDateTime spentAt = LocalDate.of(month.getYear(), month.getMonth(), rand.nextInt(days) + 1)
                        .atTime(rand.nextInt(23), rand.nextInt(59));

                expenseRepository.save(
                        Expense.builder()
                                .user(user)
                                .category(categories[rand.nextInt(categories.length)])
                                .amount(rand.nextInt(80000) + 5000)
                                .spentAt(spentAt)
                                .memo("샘플 지출")
                                .build()
                );
            }
        }
    }
}
