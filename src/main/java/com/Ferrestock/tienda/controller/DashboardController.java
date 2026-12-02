package com.Ferrestock.tienda.controller;

import com.Ferrestock.tienda.model.DashboardResumen;
import com.Ferrestock.tienda.service.DashboardService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:5174",
    "http://localhost:5175"
})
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