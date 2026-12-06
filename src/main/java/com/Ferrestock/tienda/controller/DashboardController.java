package com.Ferrestock.tienda.controller;

import com.Ferrestock.tienda.model.DashboardResumen;
import com.Ferrestock.tienda.service.DashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")

public class DashboardController {

    private final DashboardService dashboard;

    public DashboardController(DashboardService dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping("/")
    public DashboardResumen consultarResumen() {
        return dashboard.consultarResumen();
    }
}