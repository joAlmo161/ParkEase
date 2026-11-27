package com.parkease.controller;

import com.parkease.controller.dto.DashboardStats;
import com.parkease.patterns.observer.AdminDashboardObserver;
import com.parkease.patterns.observer.CustomerDashboardObserver;
import com.parkease.service.DashboardService;
import com.parkease.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AdminDashboardObserver adminObserver;
    private final CustomerDashboardObserver customerObserver;
    private final NotificationService notificationService;

    public DashboardController(DashboardService dashboardService, AdminDashboardObserver adminObserver,
                               CustomerDashboardObserver customerObserver, NotificationService notificationService) {
        this.dashboardService = dashboardService;
        this.adminObserver = adminObserver;
        this.customerObserver = customerObserver;
        this.notificationService = notificationService;
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        return dashboardService.getStats();
    }

    /** What each Observer has recorded so far. */
    @GetMapping("/activity")
    public Map<String, Object> activity() {
        return Map.of(
                "adminActivity", adminObserver.getRecentActivity(),
                "customerUpdates", customerObserver.getAvailabilityUpdates(),
                "notifications", notificationService.getNotifications());
    }
}
