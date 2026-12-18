package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.SkillDtos.*;
import com.skillbridge.tracker.entity.Skill;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class SkillService {
    private final SkillRepository repository;
    public SkillService(SkillRepository repository){this.repository=repository;}
    public List<Response> list(Boolean active){
        return repository.findAll().stream()
            .filter(s->active==null || s.isActive()==active)
            .map(Response::from).toList();
    }
    public Response get(Long id){
        return Response.from(repository.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Skill not found")));
    }
    @Transactional
    public Response create(Request request){
        if(repository.existsByNameIgnoreCase(request.name()))
            throw new ApiException(HttpStatus.CONFLICT,"Skill name already exists");
        Skill s=new Skill(); s.setName(request.name()); s.setCategory(request.category());
        s.setDescription(request.description()); s.setActive(request.active()!=null&&request.active());
        return Response.from(repository.save(s));
    }
    @Transactional
    public Response update(Long id,Request request){
        Skill s=repository.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Skill not found"));
        repository.findByNameIgnoreCase(request.name()).ifPresent(existing->{
            if(!existing.getId().equals(id)) throw new ApiException(HttpStatus.CONFLICT,"Skill name already exists");
        });
        s.setName(request.name()); s.setCategory(request.category()); s.setDescription(request.description());
        s.setActive(request.active()!=null&&request.active());
        return Response.from(repository.save(s));
    }
    @Transactional
    public void deactivate(Long id){
        Skill s=repository.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Skill not found"));
        s.setActive(false); repository.save(s);
    }
}
