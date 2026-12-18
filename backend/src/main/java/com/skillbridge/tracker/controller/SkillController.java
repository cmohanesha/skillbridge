package com.skillbridge.tracker.controller;

import com.skillbridge.tracker.dto.SkillDtos.*;
import com.skillbridge.tracker.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/skills")
@CrossOrigin(origins="*")
public class SkillController {
    private final SkillService service;
    public SkillController(SkillService service){this.service=service;}
    @GetMapping public List<Response> list(@RequestParam(required=false) Boolean active){return service.list(active);}
    @GetMapping("/{id}") public Response get(@PathVariable Long id){return service.get(id);}
    @PostMapping public ResponseEntity<Response> create(@Valid @RequestBody Request request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @PutMapping("/{id}") public Response update(@PathVariable Long id,@Valid @RequestBody Request request){
        return service.update(id,request);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){
        service.deactivate(id); return ResponseEntity.noContent().build();
    }
}
