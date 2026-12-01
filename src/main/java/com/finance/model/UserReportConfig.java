package com.finance.model;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDate;

@Getter
@Builder
@ToString
public class UserReportConfig {

    private String reportTitle;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean includeCategories;
    private boolean includeCharts;
    private String exportFormat;
}