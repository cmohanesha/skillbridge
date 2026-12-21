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
    @GetMapping("/learning-resources/{resourceId}") public ResourceResponse resource(@PathVariable Long resourceId){return service.getResource(resourceId);}
    @PostMapping("/learning-resources") public ResponseEntity<ResourceResponse> create(@Valid @RequestBody ResourceRequest request){return ResponseEntity.status(HttpStatus.CREATED).body(service.createResource(request));}
    @PutMapping("/learning-resources/{resourceId}") public ResourceResponse update(@PathVariable Long resourceId,@Valid @RequestBody ResourceRequest request){return service.updateResource(resourceId,request);}
    @DeleteMapping("/learning-resources/{resourceId}") public ResponseEntity<Void> delete(@PathVariable Long resourceId){service.deleteResource(resourceId);return ResponseEntity.noContent().build();}
    @GetMapping("/employees/{employeeId}/learning-recommendations") public List<Recommendation> recommendations(@PathVariable Long employeeId,@RequestParam(required=false) Long roleId){return service.recommendations(employeeId,roleId);}
    @GetMapping("/employees/{employeeId}/learning-progress") public List<ProgressResponse> progress(@PathVariable Long employeeId){return service.progressList(employeeId);}
    @GetMapping("/employees/{employeeId}/learning-progress/summary") public ProgressSummary progressSummary(@PathVariable Long employeeId){return service.progressSummary(employeeId);}
    @PostMapping("/employees/{employeeId}/learning-progress") public ResponseEntity<ProgressResponse> createProgress(@PathVariable Long employeeId,@Valid @RequestBody ProgressCreate request){return ResponseEntity.status(HttpStatus.CREATED).body(service.createProgress(employeeId,request));}
    @PutMapping("/employees/{employeeId}/learning-progress/{resourceId}") public ProgressResponse updateProgress(@PathVariable Long employeeId,@PathVariable Long resourceId,@Valid @RequestBody ProgressUpdate request){return service.updateProgress(employeeId,resourceId,request);}
    @PostMapping("/employees/{employeeId}/learning-progress/{resourceId}/start") public ProgressResponse startLearning(@PathVariable Long employeeId,@PathVariable Long resourceId){return service.startLearning(employeeId,resourceId);}
    @PostMapping("/employees/{employeeId}/learning-progress/{resourceId}/complete") public ProgressResponse completeLearning(@PathVariable Long employeeId,@PathVariable Long resourceId){return service.completeLearning(employeeId,resourceId);}
}
