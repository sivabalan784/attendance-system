package com.attendance.controller;

import com.attendance.dto.AttendanceResponse;
import com.attendance.dto.MonthlySummaryResponse;
import com.attendance.entity.Employee;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.service.AttendanceService;
import com.attendance.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

/**
 * Web Controller for Thymeleaf HTML pages.
 * Returns view names (templates/xxx.html) instead of JSON.
 */
@Controller
@RequiredArgsConstructor
public class WebController {

    private final AttendanceService attendanceService;
    private final EmployeeService employeeService;

    // ─────────────────────────────────────────────
    // AUTH PAGES
    // ─────────────────────────────────────────────

    /** GET /login → templates/login.html */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ─────────────────────────────────────────────
    // DASHBOARD
    // ─────────────────────────────────────────────

    /**
     * GET /dashboard
     * Main page for employees and admins after login.
     * Loads today's attendance, recent history, and monthly summary.
     */
    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Authentication authentication, Model model) {
        String email = principal.getName();
        Employee employee = employeeService.getEmployeeEntityByEmail(email);

        // Add employee name to page
        model.addAttribute("employeeName", employee.getName());
        model.addAttribute("employeeRole", employee.getRole().name());

        // Today's attendance (may not exist yet)
        try {
            AttendanceResponse today = attendanceService.getTodayAttendance(email);
            model.addAttribute("todayAttendance", today);
            model.addAttribute("checkedIn", today.getCheckIn() != null);
            model.addAttribute("checkedOut", today.getCheckOut() != null);
        } catch (ResourceNotFoundException e) {
            // No record yet — employee hasn't checked in
            model.addAttribute("todayAttendance", null);
            model.addAttribute("checkedIn", false);
            model.addAttribute("checkedOut", false);
        }

        // Recent attendance history (last 10 records)
        List<AttendanceResponse> history = attendanceService.getMyHistory(email);
        model.addAttribute("attendanceHistory", history.stream().limit(10).toList());

        // Monthly summary for current month
        int month = LocalDate.now().getMonthValue();
        int year  = LocalDate.now().getYear();
        MonthlySummaryResponse summary = attendanceService.getMonthlySummary(email, month, year);
        model.addAttribute("monthlySummary", summary);
        model.addAttribute("currentMonth", LocalDate.now().getMonth().toString());
        model.addAttribute("currentYear", year);

        // Flag for admin-specific menu
        boolean isAdmin = authentication.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        model.addAttribute("isAdmin", isAdmin);

        return "dashboard";
    }

    // ─────────────────────────────────────────────
    // CHECK-IN / CHECK-OUT (Form POST → redirect)
    // ─────────────────────────────────────────────

    /**
     * POST /attendance/checkin
     * Handles check-in from the dashboard button.
     * Redirects back to dashboard with a success/error message.
     */
    @PostMapping("/attendance/checkin")
    public String checkIn(Principal principal,
                          org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttrs) {
        try {
            attendanceService.checkIn(principal.getName());
            redirectAttrs.addFlashAttribute("successMessage", "✅ Checked in successfully!");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMessage", "❌ " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    /**
     * POST /attendance/checkout
     * Handles check-out from the dashboard button.
     */
    @PostMapping("/attendance/checkout")
    public String checkOut(Principal principal,
                           org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttrs) {
        try {
            attendanceService.checkOut(principal.getName());
            redirectAttrs.addFlashAttribute("successMessage", "✅ Checked out successfully!");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("errorMessage", "❌ " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    // ─────────────────────────────────────────────
    // ADMIN PAGES
    // ─────────────────────────────────────────────

    /**
     * GET /admin/employees → templates/admin/employees.html
     * Admin page: list of all employees.
     */
    @GetMapping("/admin/employees")
    public String adminEmployees(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "admin/employees";
    }

    /**
     * GET /admin/daily → templates/admin/daily-report.html
     * Admin page: daily attendance report. Defaults to today.
     */
    @GetMapping("/admin/daily")
    public String adminDailyReport(@RequestParam(required = false) String date, Model model) {
        LocalDate reportDate = (date != null) ? LocalDate.parse(date) : LocalDate.now();
        model.addAttribute("attendanceList", attendanceService.getDailyReport(reportDate));
        model.addAttribute("reportDate", reportDate.toString());
        return "admin/daily-report";
    }

    /**
     * GET /admin/monthly → templates/admin/monthly-report.html
     * Admin page: monthly attendance report.
     */
    @GetMapping("/admin/monthly")
    public String adminMonthlyReport(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Model model) {
        int m = (month != null) ? month : LocalDate.now().getMonthValue();
        int y = (year  != null) ? year  : LocalDate.now().getYear();
        model.addAttribute("attendanceList", attendanceService.getMonthlyReport(m, y));
        model.addAttribute("month", m);
        model.addAttribute("year", y);
        return "admin/monthly-report";
    }
}