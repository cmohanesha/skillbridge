package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.dto.GapDtos.*;
import com.skillbridge.tracker.service.SkillGapService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins="*")
public class GapAnalysisController {
    private final SkillGapService service;
    public GapAnalysisController(SkillGapService service){this.service=service;}
    @GetMapping("/employees/{employeeId}/gap-analysis")
    public List<RoleGap> analyze(@PathVariable Long employeeId,@RequestParam(required=false) Long roleId){
        return service.analyze(employeeId,roleId);
    }
}
