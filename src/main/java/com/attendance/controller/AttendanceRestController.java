package com.attendance.controller;

import com.attendance.dto.AttendanceResponse;
import com.attendance.dto.MonthlySummaryResponse;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Attendance APIs.
 * Principal = currently logged-in user (injected by Spring Security).
 *
 * Test with Postman (must be authenticated via session or Basic Auth):
 *   POST /api/attendance/checkin
 *   POST /api/attendance/checkout
 *   GET  /api/attendance/today
 *   GET  /api/attendance/my
 *   GET  /api/attendance/report/monthly?month=1&year=2024
 *   GET  /api/admin/attendance/daily?date=2024-01-15
 *   GET  /api/admin/attendance/monthly?month=1&year=2024
 */
@RestController
@RequiredArgsConstructor
public class AttendanceRestController {

    private final AttendanceService attendanceService;

    // ─────────────────────────────────────────────
    // EMPLOYEE ENDPOINTS
    // ─────────────────────────────────────────────

    /**
     * POST /api/attendance/checkin
     * Employee checks in for today (only once per day allowed).
     */
    @PostMapping("/api/attendance/checkin")
    public ResponseEntity<AttendanceResponse> checkIn(Principal principal) {
        // principal.getName() returns the logged-in user's email
        return ResponseEntity.ok(attendanceService.checkIn(principal.getName()));
    }

    /**
     * POST /api/attendance/checkout
     * Employee checks out for today.
     */
    @PostMapping("/api/attendance/checkout")
    public ResponseEntity<AttendanceResponse> checkOut(Principal principal) {
        return ResponseEntity.ok(attendanceService.checkOut(principal.getName()));
    }

    /**
     * GET /api/attendance/today
     * Get today's attendance record for the logged-in employee.
     */
    @GetMapping("/api/attendance/today")
    public ResponseEntity<AttendanceResponse> getToday(Principal principal) {
        return ResponseEntity.ok(attendanceService.getTodayAttendance(principal.getName()));
    }

    /**
     * GET /api/attendance/my
     * Get full attendance history for the logged-in employee.
     */
    @GetMapping("/api/attendance/my")
    public ResponseEntity<List<AttendanceResponse>> getMyHistory(Principal principal) {
        return ResponseEntity.ok(attendanceService.getMyHistory(principal.getName()));
    }

    /**
     * GET /api/attendance/report/monthly?month=1&year=2024
     * Get monthly summary (total days + total hours) for the logged-in employee.
     */
    @GetMapping("/api/attendance/report/monthly")
    public ResponseEntity<MonthlySummaryResponse> getMonthlySummary(
            Principal principal,
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(attendanceService.getMonthlySummary(principal.getName(), month, year));
    }

    // ─────────────────────────────────────────────
    // ADMIN ENDPOINTS
    // ─────────────────────────────────────────────

    /**
     * GET /api/admin/attendance/daily?date=2024-01-15
     * Admin: get all employee attendance records for a specific date.
     */
    @GetMapping("/api/admin/attendance/daily")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AttendanceResponse>> getDailyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(attendanceService.getDailyReport(date));
    }

    /**
     * GET /api/admin/attendance/monthly?month=1&year=2024
     * Admin: get all employee attendance records for a specific month.
     */
    @GetMapping("/api/admin/attendance/monthly")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AttendanceResponse>> getMonthlyReport(
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(attendanceService.getMonthlyReport(month, year));
    }
}