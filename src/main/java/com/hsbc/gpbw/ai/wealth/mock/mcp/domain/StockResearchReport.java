package com.hsbc.gpbw.ai.wealth.mock.mcp.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "stock_research_reports")
public class StockResearchReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stock_id", nullable = false, unique = true)
    private Stock stock;

    @Column(nullable = false, length = 128)
    private String analystFirm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private RecommendationRating rating;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal targetPrice;

    @Column(nullable = false)
    private LocalDate reportDate;

    @Column(nullable = false, length = 2048)
    private String summary;

    @Column(precision = 20, scale = 2)
    private BigDecimal marketCap;

    @Column(precision = 10, scale = 2)
    private BigDecimal peRatio;

    @Column(precision = 10, scale = 2)
    private BigDecimal epsTtm;

    @Column(precision = 5, scale = 2)
    private BigDecimal dividendYieldPercent;

    @Column(precision = 19, scale = 4)
    private BigDecimal weekHigh52;

    @Column(precision = 19, scale = 4)
    private BigDecimal weekLow52;
}
