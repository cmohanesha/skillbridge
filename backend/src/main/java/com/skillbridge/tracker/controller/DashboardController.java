package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.service.DashboardService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins="*")
public class DashboardController {
    private final DashboardService service;
    public DashboardController(DashboardService service){this.service=service;}
    @GetMapping("/readiness")
    public List<DashboardService.DashboardRow> readiness(@RequestParam(required=false) Long roleId,
                                                         @RequestParam(required=false) Integer minimumPercentage,
                                                         @RequestParam(required=false) Integer maximumPercentage,
                                                         @RequestParam(required=false) Long skillId){
        int minimum = minimumPercentage == null ? 0 : minimumPercentage;
        int maximum = maximumPercentage == null ? 100 : maximumPercentage;
        if(minimum<0 || minimum>100 || maximum<0 || maximum>100)
            throw new com.skillbridge.tracker.exception.ApiException(org.springframework.http.HttpStatus.BAD_REQUEST,"Percentage range must be from 0 to 100");
        if(minimum>maximum)
            throw new com.skillbridge.tracker.exception.ApiException(org.springframework.http.HttpStatus.BAD_REQUEST,"Minimum percentage cannot exceed maximum percentage");
        return service.rows(roleId,minimum,maximum,skillId);
    }
}
