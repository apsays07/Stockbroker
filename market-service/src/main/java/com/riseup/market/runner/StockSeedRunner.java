package com.riseup.market.runner;

import com.riseup.market.entity.MarketStatus;
import com.riseup.market.entity.Stock;
import com.riseup.market.repository.StockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class StockSeedRunner implements CommandLineRunner {

    private final StockRepository stockRepository;

    @Override
    public void run(String... args) throws Exception {
        if (stockRepository.count() == 0) {
            log.info("Database is empty. Commencing initial stock data seeding...");

            List<Stock> initialStocks = List.of(
                    Stock.builder()
                            .symbol("RELIANCE")
                            .companyName("Reliance Industries Ltd.")
                            .sector("Energy")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(1985623.40))
                            .currentPrice(BigDecimal.valueOf(2924.50))
                            .peRatio(BigDecimal.valueOf(26.40))
                            .week52High(BigDecimal.valueOf(3024.90))
                            .week52Low(BigDecimal.valueOf(2220.30))
                            .previousClose(BigDecimal.valueOf(2920.00))
                            .dayHigh(BigDecimal.valueOf(2930.00))
                            .dayLow(BigDecimal.valueOf(2915.00))
                            .volume(1245600L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("TCS")
                            .companyName("Tata Consultancy Services Ltd.")
                            .sector("Technology")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(1465203.10))
                            .currentPrice(BigDecimal.valueOf(4020.15))
                            .peRatio(BigDecimal.valueOf(30.15))
                            .week52High(BigDecimal.valueOf(4254.40))
                            .week52Low(BigDecimal.valueOf(3150.00))
                            .previousClose(BigDecimal.valueOf(4015.00))
                            .dayHigh(BigDecimal.valueOf(4035.00))
                            .dayLow(BigDecimal.valueOf(4005.00))
                            .volume(895000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("INFY")
                            .companyName("Infosys Ltd.")
                            .sector("Technology")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(678540.20))
                            .currentPrice(BigDecimal.valueOf(1625.30))
                            .peRatio(BigDecimal.valueOf(24.80))
                            .week52High(BigDecimal.valueOf(1760.00))
                            .week52Low(BigDecimal.valueOf(1215.40))
                            .previousClose(BigDecimal.valueOf(1630.00))
                            .dayHigh(BigDecimal.valueOf(1635.00))
                            .dayLow(BigDecimal.valueOf(1620.00))
                            .volume(1542000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("HDFCBANK")
                            .companyName("HDFC Bank Ltd.")
                            .sector("Financial Services")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(1125430.80))
                            .currentPrice(BigDecimal.valueOf(1445.80))
                            .peRatio(BigDecimal.valueOf(18.20))
                            .week52High(BigDecimal.valueOf(1757.50))
                            .week52Low(BigDecimal.valueOf(1363.55))
                            .previousClose(BigDecimal.valueOf(1450.00))
                            .dayHigh(BigDecimal.valueOf(1455.00))
                            .dayLow(BigDecimal.valueOf(1440.00))
                            .volume(2450000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("ICICIBANK")
                            .companyName("ICICI Bank Ltd.")
                            .sector("Financial Services")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(742150.90))
                            .currentPrice(BigDecimal.valueOf(1085.45))
                            .peRatio(BigDecimal.valueOf(17.90))
                            .week52High(BigDecimal.valueOf(1115.00))
                            .week52Low(BigDecimal.valueOf(898.30))
                            .previousClose(BigDecimal.valueOf(1080.00))
                            .dayHigh(BigDecimal.valueOf(1090.00))
                            .dayLow(BigDecimal.valueOf(1078.00))
                            .volume(1860000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("LT")
                            .companyName("Larsen & Toubro Ltd.")
                            .sector("Industrials")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(498520.30))
                            .currentPrice(BigDecimal.valueOf(3542.10))
                            .peRatio(BigDecimal.valueOf(35.20))
                            .week52High(BigDecimal.valueOf(3730.00))
                            .week52Low(BigDecimal.valueOf(2160.05))
                            .previousClose(BigDecimal.valueOf(3535.00))
                            .dayHigh(BigDecimal.valueOf(3555.00))
                            .dayLow(BigDecimal.valueOf(3525.00))
                            .volume(450000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("ITC")
                            .companyName("ITC Ltd.")
                            .sector("Consumer Goods")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(528640.70))
                            .currentPrice(BigDecimal.valueOf(424.95))
                            .peRatio(BigDecimal.valueOf(25.90))
                            .week52High(BigDecimal.valueOf(499.70))
                            .week52Low(BigDecimal.valueOf(399.30))
                            .previousClose(BigDecimal.valueOf(425.00))
                            .dayHigh(BigDecimal.valueOf(427.00))
                            .dayLow(BigDecimal.valueOf(423.00))
                            .volume(3150000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("SBIN")
                            .companyName("State Bank of India")
                            .sector("Financial Services")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(678450.60))
                            .currentPrice(BigDecimal.valueOf(758.20))
                            .peRatio(BigDecimal.valueOf(10.50))
                            .week52High(BigDecimal.valueOf(790.00))
                            .week52Low(BigDecimal.valueOf(501.55))
                            .previousClose(BigDecimal.valueOf(755.00))
                            .dayHigh(BigDecimal.valueOf(762.00))
                            .dayLow(BigDecimal.valueOf(753.00))
                            .volume(2250000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("BHARTIARTL")
                            .companyName("Bharti Airtel Ltd.")
                            .sector("Telecommunication")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(685410.10))
                            .currentPrice(BigDecimal.valueOf(1194.50))
                            .peRatio(BigDecimal.valueOf(55.40))
                            .week52High(BigDecimal.valueOf(1230.00))
                            .week52Low(BigDecimal.valueOf(735.80))
                            .previousClose(BigDecimal.valueOf(1190.00))
                            .dayHigh(BigDecimal.valueOf(1202.00))
                            .dayLow(BigDecimal.valueOf(1185.00))
                            .volume(1420000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build(),
                    Stock.builder()
                            .symbol("KOTAKBANK")
                            .companyName("Kotak Mahindra Bank Ltd.")
                            .sector("Financial Services")
                            .exchange("NSE")
                            .marketCap(BigDecimal.valueOf(342150.30))
                            .currentPrice(BigDecimal.valueOf(1724.80))
                            .peRatio(BigDecimal.valueOf(19.40))
                            .week52High(BigDecimal.valueOf(2064.00))
                            .week52Low(BigDecimal.valueOf(1645.00))
                            .previousClose(BigDecimal.valueOf(1730.00))
                            .dayHigh(BigDecimal.valueOf(1735.00))
                            .dayLow(BigDecimal.valueOf(1715.00))
                            .volume(920000L)
                            .marketStatus(MarketStatus.OPEN)
                            .isActive(true)
                            .build()
            );

            stockRepository.saveAll(initialStocks);
            log.info("Successfully seeded {} initial stock records.", initialStocks.size());
        } else {
            log.info("Stock records already exist in database. Skipping data seeding.");
        }
    }
}
