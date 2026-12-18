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
        if(minimumPercentage!=null&&(minimumPercentage<0||minimumPercentage>100)||
           maximumPercentage!=null&&(maximumPercentage<0||maximumPercentage>100))
            throw new com.skillbridge.tracker.exception.ApiException(org.springframework.http.HttpStatus.BAD_REQUEST,"Percentage range must be from 0 to 100");
        return service.rows(roleId,minimumPercentage,maximumPercentage,skillId);
    }
}
