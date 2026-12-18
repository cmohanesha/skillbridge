package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.dto.TargetRoleDtos.*;
import com.skillbridge.tracker.service.TargetRoleService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins="*")
public class TargetRoleController {
    private final TargetRoleService service;
    public TargetRoleController(TargetRoleService service){this.service=service;}
    @GetMapping("/target-roles") public List<Response> list(){return service.list();}
    @GetMapping("/target-roles/{id}") public Response get(@PathVariable Long id){return service.get(id);}
    @PostMapping("/target-roles") public ResponseEntity<Response> create(@Valid @RequestBody Request request){return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));}
    @PutMapping("/target-roles/{id}") public Response update(@PathVariable Long id,@Valid @RequestBody Request request){return service.update(id,request);}
    @DeleteMapping("/target-roles/{id}") public ResponseEntity<Void> deactivate(@PathVariable Long id){service.deactivate(id);return ResponseEntity.noContent().build();}
    @PostMapping("/employees/{employeeId}/target-roles/{roleId}") public ResponseEntity<Void> assign(@PathVariable Long employeeId,@PathVariable Long roleId){service.assign(employeeId,roleId);return ResponseEntity.status(HttpStatus.CREATED).build();}
    @DeleteMapping("/employees/{employeeId}/target-roles/{roleId}") public ResponseEntity<Void> remove(@PathVariable Long employeeId,@PathVariable Long roleId){service.removeAssignment(employeeId,roleId);return ResponseEntity.noContent().build();}
}
