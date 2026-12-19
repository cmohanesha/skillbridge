package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.dto.EmployeeSkillDtos.*;
import com.skillbridge.tracker.service.EmployeeSkillService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees/{employeeId}/skills")
@CrossOrigin(origins="*")
public class EmployeeSkillController {
    private final EmployeeSkillService service;
    public EmployeeSkillController(EmployeeSkillService service){this.service=service;}
    @GetMapping public List<Response> list(@PathVariable Long employeeId){return service.list(employeeId);}
    @PostMapping public ResponseEntity<Response> assign(@PathVariable Long employeeId,@Valid @RequestBody Request request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.assign(employeeId,request));
    }
    @PutMapping("/{skillId}") public Response update(@PathVariable Long employeeId,@PathVariable Long skillId,
                                                     @Valid @RequestBody UpdateRequest request){
        return service.update(employeeId,skillId,request);
    }
    @DeleteMapping("/{skillId}") public ResponseEntity<Void> remove(@PathVariable Long employeeId,@PathVariable Long skillId){
        service.remove(employeeId,skillId); return ResponseEntity.noContent().build();
    }
}
