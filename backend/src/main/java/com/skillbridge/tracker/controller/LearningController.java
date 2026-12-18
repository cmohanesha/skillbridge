package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.dto.LearningDtos.*;
import com.skillbridge.tracker.service.LearningService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins="*")
public class LearningController {
    private final LearningService service;
    public LearningController(LearningService service){this.service=service;}
    @GetMapping("/learning-resources") public List<ResourceResponse> resources(){return service.listResources();}
    @PostMapping("/learning-resources") public ResponseEntity<ResourceResponse> create(@Valid @RequestBody ResourceRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.createResource(request));}
    @GetMapping("/employees/{employeeId}/learning-recommendations") public List<Recommendation> recommendations(@PathVariable Long employeeId,@RequestParam(required=false) Long roleId){return service.recommendations(employeeId,roleId);}
    @GetMapping("/employees/{employeeId}/learning-progress") public List<ProgressResponse> progress(@PathVariable Long employeeId){return service.progressList(employeeId);}
    @PostMapping("/employees/{employeeId}/learning-progress") public ResponseEntity<ProgressResponse> createProgress(@PathVariable Long employeeId,@Valid @RequestBody ProgressCreate request){return ResponseEntity.status(HttpStatus.CREATED).body(service.createProgress(employeeId,request));}
    @PutMapping("/employees/{employeeId}/learning-progress/{resourceId}") public ProgressResponse updateProgress(@PathVariable Long employeeId,@PathVariable Long resourceId,@Valid @RequestBody ProgressUpdate request){return service.updateProgress(employeeId,resourceId,request);}
}
