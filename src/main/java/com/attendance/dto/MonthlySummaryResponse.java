package com.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for monthly attendance summary.
 * Shows total days present and total hours worked in a month.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlySummaryResponse {

    private String employeeName;
    private int month;
    private int year;
    private long totalDaysPresent;   // Days with PRESENT status
    private long totalDaysIncomplete; // Days with INCOMPLETE status
    private double totalHoursWorked; // Sum of working hours
}