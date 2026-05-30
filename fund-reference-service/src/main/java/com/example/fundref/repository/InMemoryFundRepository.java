package com.example.fundref.repository;

import com.example.grpc.fund.Fund;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryFundRepository {

    private final Map<String, Fund> fundMap = new ConcurrentHashMap<>();

    public InMemoryFundRepository() {
        initData();
    }

    private void initData() {
        // Pre-populate 10 static funds with realistic data
        saveFund(Fund.newBuilder()
                .setFundId("FUND-001")
                .setName("Vanguard S&P 500 ETF")
                .setTicker("VOO")
                .setAssetClass("Equity")
                .setNetAssetValue(485.25)
                .setCurrency("USD")
                .setManager("Vanguard Group")
                .setCustodian("State Street Bank")
                .setCountry("USA")
                .setExpenseRatio(0.03)
                .setTotalAssets(1140000.0) // 1.14 Trillion
                .setStatus("ACTIVE")
                .setInceptionDate("2010-09-07")
                .setYtdReturn(11.20)
                .setOneYearReturn(26.50)
                .setThreeYearReturn(8.80)
                .setFiveYearReturn(14.20)
                .setRiskProfile("MEDIUM_HIGH")
                .setMinInvestment(100.0)
                .setMaxInvestment(999999999.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-002")
                .setName("Fidelity Contrafund")
                .setTicker("FCNTX")
                .setAssetClass("Equity")
                .setNetAssetValue(18.95)
                .setCurrency("USD")
                .setManager("Fidelity Investments")
                .setCustodian("BNY Mellon")
                .setCountry("USA")
                .setExpenseRatio(0.39)
                .setTotalAssets(135000.0)
                .setStatus("ACTIVE")
                .setInceptionDate("1967-05-17")
                .setYtdReturn(15.45)
                .setOneYearReturn(34.20)
                .setThreeYearReturn(7.20)
                .setFiveYearReturn(16.50)
                .setRiskProfile("HIGH")
                .setMinInvestment(0.0) // No minimum
                .setMaxInvestment(500000000.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-003")
                .setName("Schwab U.S. Broad Market ETF")
                .setTicker("SCHB")
                .setAssetClass("Equity")
                .setNetAssetValue(58.40)
                .setCurrency("USD")
                .setManager("Charles Schwab")
                .setCustodian("State Street Bank")
                .setCountry("USA")
                .setExpenseRatio(0.03)
                .setTotalAssets(27500.0)
                .setStatus("ACTIVE")
                .setInceptionDate("2009-11-03")
                .setYtdReturn(10.85)
                .setOneYearReturn(25.90)
                .setThreeYearReturn(8.20)
                .setFiveYearReturn(13.90)
                .setRiskProfile("MEDIUM_HIGH")
                .setMinInvestment(1.0)
                .setMaxInvestment(100000000.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-004")
                .setName("iShares Core MSCI EAFE ETF")
                .setTicker("IEFA")
                .setAssetClass("International Equity")
                .setNetAssetValue(72.10)
                .setCurrency("USD")
                .setManager("BlackRock iShares")
                .setCustodian("JPMorgan Chase")
                .setCountry("USA")
                .setExpenseRatio(0.07)
                .setTotalAssets(115000.0)
                .setStatus("ACTIVE")
                .setInceptionDate("2012-10-18")
                .setYtdReturn(5.30)
                .setOneYearReturn(12.40)
                .setThreeYearReturn(3.80)
                .setFiveYearReturn(7.10)
                .setRiskProfile("MEDIUM_HIGH")
                .setMinInvestment(50.0)
                .setMaxInvestment(250000000.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-005")
                .setName("Vanguard Total Bond Market ETF")
                .setTicker("BND")
                .setAssetClass("Fixed Income")
                .setNetAssetValue(71.85)
                .setCurrency("USD")
                .setManager("Vanguard Group")
                .setCustodian("State Street Bank")
                .setCountry("USA")
                .setExpenseRatio(0.03)
                .setTotalAssets(310000.0)
                .setStatus("ACTIVE")
                .setInceptionDate("2007-04-03")
                .setYtdReturn(-1.50)
                .setOneYearReturn(2.40)
                .setThreeYearReturn(-3.10)
                .setFiveYearReturn(-0.20)
                .setRiskProfile("LOW_MEDIUM")
                .setMinInvestment(100.0)
                .setMaxInvestment(999999999.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-006")
                .setName("Invesco QQQ Trust")
                .setTicker("QQQ")
                .setAssetClass("Equity")
                .setNetAssetValue(445.60)
                .setCurrency("USD")
                .setManager("Invesco")
                .setCustodian("BNY Mellon")
                .setCountry("USA")
                .setExpenseRatio(0.20)
                .setTotalAssets(260000.0)
                .setStatus("ACTIVE")
                .setInceptionDate("1999-03-10")
                .setYtdReturn(12.95)
                .setOneYearReturn(33.10)
                .setThreeYearReturn(10.50)
                .setFiveYearReturn(20.40)
                .setRiskProfile("HIGH")
                .setMinInvestment(150.0)
                .setMaxInvestment(1000000000.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-007")
                .setName("SPDR Gold Shares")
                .setTicker("GLD")
                .setAssetClass("Commodities")
                .setNetAssetValue(215.80)
                .setCurrency("USD")
                .setManager("State Street Global Advisors")
                .setCustodian("HSBC Bank USA")
                .setCountry("USA")
                .setExpenseRatio(0.40)
                .setTotalAssets(58000.0)
                .setStatus("ACTIVE")
                .setInceptionDate("2004-11-18")
                .setYtdReturn(14.20)
                .setOneYearReturn(18.50)
                .setThreeYearReturn(9.10)
                .setFiveYearReturn(10.50)
                .setRiskProfile("MEDIUM")
                .setMinInvestment(200.0)
                .setMaxInvestment(300000000.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-008")
                .setName("Vanguard Real Estate ETF")
                .setTicker("VNQ")
                .setAssetClass("Real Estate")
                .setNetAssetValue(81.90)
                .setCurrency("USD")
                .setManager("Vanguard Group")
                .setCustodian("State Street Bank")
                .setCountry("USA")
                .setExpenseRatio(0.12)
                .setTotalAssets(31000.0)
                .setStatus("ACTIVE")
                .setInceptionDate("2004-09-23")
                .setYtdReturn(-4.20)
                .setOneYearReturn(5.80)
                .setThreeYearReturn(-1.80)
                .setFiveYearReturn(3.10)
                .setRiskProfile("MEDIUM_HIGH")
                .setMinInvestment(100.0)
                .setMaxInvestment(500000000.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-009")
                .setName("ARK Innovation ETF")
                .setTicker("ARKK")
                .setAssetClass("Equity")
                .setNetAssetValue(42.30)
                .setCurrency("USD")
                .setManager("ARK Invest")
                .setCustodian("BNY Mellon")
                .setCountry("USA")
                .setExpenseRatio(0.75)
                .setTotalAssets(6800.0)
                .setStatus("ACTIVE")
                .setInceptionDate("2014-10-31")
                .setYtdReturn(-12.40)
                .setOneYearReturn(4.20)
                .setThreeYearReturn(-22.50)
                .setFiveYearReturn(2.40)
                .setRiskProfile("VERY_HIGH")
                .setMinInvestment(10.0)
                .setMaxInvestment(100000000.0)
                .build());

        saveFund(Fund.newBuilder()
                .setFundId("FUND-010")
                .setName("BlackRock Global Allocation Fund")
                .setTicker("MDLOX")
                .setAssetClass("Multi-Asset")
                .setNetAssetValue(64.15)
                .setCurrency("USD")
                .setManager("BlackRock")
                .setCustodian("JPMorgan Chase")
                .setCountry("USA")
                .setExpenseRatio(0.81)
                .setTotalAssets(15600.0)
                .setStatus("SUSPENDED")
                .setInceptionDate("1989-02-03")
                .setYtdReturn(4.80)
                .setOneYearReturn(11.60)
                .setThreeYearReturn(3.10)
                .setFiveYearReturn(6.80)
                .setRiskProfile("MEDIUM")
                .setMinInvestment(1000.0)
                .setMaxInvestment(150000000.0)
                .build());
    }

    public synchronized void saveFund(Fund fund) {
        fundMap.put(fund.getFundId(), fund);
    }

    public Optional<Fund> findById(String fundId) {
        return Optional.ofNullable(fundMap.get(fundId));
    }

    public synchronized Optional<Fund> deleteById(String fundId) {
        return Optional.ofNullable(fundMap.remove(fundId));
    }
}
