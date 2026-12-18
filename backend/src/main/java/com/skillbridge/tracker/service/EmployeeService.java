package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.EmployeeDtos.*;
import com.skillbridge.tracker.entity.Employee;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.EmployeeRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class EmployeeService {
    private final EmployeeRepository repository;
    public EmployeeService(EmployeeRepository repository){this.repository=repository;}

    public Page<Response> list(int page,int size){
        return repository.findByDeletedAtIsNull(PageRequest.of(page,size)).map(Response::from);
    }
    public Response get(Long id){
        return Response.from(repository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found")));
    }
    @Transactional
    public Response create(CreateRequest request){
        if(repository.existsByEmployeeNumberAndDeletedAtIsNull(request.employeeNumber()))
            throw new ApiException(HttpStatus.CONFLICT,"Employee number already exists");
        Employee e=new Employee(); e.setEmployeeNumber(request.employeeNumber());
        e.setName(request.name()); e.setDepartment(request.department());
        e.setStatus(request.status()==null?Employee.Status.ACTIVE:request.status());
        return Response.from(repository.save(e));
    }
    @Transactional
    public Response update(Long id,UpdateRequest request){
        Employee e=repository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        if(!e.getEmployeeNumber().equals(request.employeeNumber())
            && repository.existsByEmployeeNumberAndDeletedAtIsNull(request.employeeNumber()))
            throw new ApiException(HttpStatus.CONFLICT,"Employee number already exists");
        e.setEmployeeNumber(request.employeeNumber()); e.setName(request.name());
        e.setDepartment(request.department()); e.setStatus(request.status());
        return Response.from(repository.save(e));
    }
    @Transactional
    public void softDelete(Long id){
        Employee e=repository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        e.setDeletedAt(LocalDateTime.now());
        repository.save(e);
    }
}
