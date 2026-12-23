package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.dto.EmployeeDtos.*;
import com.skillbridge.tracker.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins="*")
public class EmployeeController {
    private final EmployeeService service;
    public EmployeeController(EmployeeService service){this.service=service;}
    @GetMapping public Page<Response> list(@RequestParam(defaultValue="0") int page,
                                           @RequestParam(defaultValue="20") int size){return service.list(page,size);}
    @GetMapping("/options") public List<Option> options(){return service.listOptions();}
    @GetMapping("/{id}") public Response get(@PathVariable Long id){return service.get(id);}
    @PostMapping public ResponseEntity<Response> create(@Valid @RequestBody CreateRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @PutMapping("/{id}") public Response update(@PathVariable Long id,@Valid @RequestBody UpdateRequest request){
        return service.update(id,request);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){
        service.softDelete(id); return ResponseEntity.noContent().build();
    }
}
