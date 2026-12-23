package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.EmployeeDtos.*;
import com.skillbridge.tracker.entity.Employee;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.EmployeeRepository;
import com.skillbridge.tracker.repository.TargetRoleRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmployeeService {
    private final EmployeeRepository repository;
    private final TargetRoleRepository roleRepository;
    public EmployeeService(EmployeeRepository repository, TargetRoleRepository roleRepository){
        this.repository=repository;
        this.roleRepository=roleRepository;
    }

    public Page<Response> list(int page,int size){
        return repository.findByDeletedAtIsNull(PageRequest.of(page,size)).map(Response::from);
    }
    public List<Option> listOptions(){
        return repository.findByDeletedAtIsNullOrderByNameAsc().stream().map(Option::from).toList();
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
        var selectedRole=resolveCurrentRole(request.currentRoleId());
        e.setCurrentRole(selectedRole);
        if(selectedRole!=null) e.getTargetRoles().add(selectedRole);
        return Response.from(repository.save(e));
    }
    @Transactional
    public Response update(Long id,UpdateRequest request){
        Employee e=repository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        if(!e.getEmployeeNumber().equals(request.employeeNumber())
            && repository.existsByEmployeeNumberAndDeletedAtIsNull(request.employeeNumber()))
            throw new ApiException(HttpStatus.CONFLICT,"Employee number already exists");
        var previousCurrentRole=e.getCurrentRole();
        var selectedRole=resolveCurrentRole(request.currentRoleId());
        e.setEmployeeNumber(request.employeeNumber()); e.setName(request.name());
        e.setDepartment(request.department()); e.setStatus(request.status());
        e.setCurrentRole(selectedRole);
        if(previousCurrentRole!=null &&
            (selectedRole==null || !previousCurrentRole.getId().equals(selectedRole.getId())))
            e.getTargetRoles().remove(previousCurrentRole);
        if(selectedRole!=null) e.getTargetRoles().add(selectedRole);
        return Response.from(repository.save(e));
    }
    @Transactional
    public void softDelete(Long id){
        Employee e=repository.findByIdAndDeletedAtIsNull(id)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Employee not found"));
        e.setDeletedAt(LocalDateTime.now());
        repository.save(e);
    }
    private com.skillbridge.tracker.entity.TargetRole resolveCurrentRole(Long roleId){
        if(roleId==null) return null;
        com.skillbridge.tracker.entity.TargetRole role=roleRepository.findById(roleId)
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Current role not found"));
        if(role.getStatus()!=com.skillbridge.tracker.entity.TargetRole.Status.ACTIVE)
            throw new ApiException(HttpStatus.CONFLICT,"Current role is not active");
        return role;
    }
}
