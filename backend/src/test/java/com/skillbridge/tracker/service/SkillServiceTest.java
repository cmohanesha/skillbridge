package com.skillbridge.tracker.service;

import com.skillbridge.tracker.dto.SkillDtos;
import com.skillbridge.tracker.entity.Skill;
import com.skillbridge.tracker.exception.ApiException;
import com.skillbridge.tracker.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SkillServiceTest {
    @Test void managesSkills() {
        SkillRepository r=mock(SkillRepository.class);
        Skill s=new Skill(); s.setId(1L); s.setName("Java"); s.setCategory("Technical"); s.setActive(true);
        when(r.findAll()).thenReturn(List.of(s));
        when(r.findById(1L)).thenReturn(Optional.of(s));
        when(r.save(any(Skill.class))).thenReturn(s);
        when(r.existsByNameIgnoreCase("Java")).thenReturn(false);
        SkillService service=new SkillService(r);
        assertEquals(1,service.list(true).size());
        assertEquals("Java",service.get(1L).name());
        var created=service.create(new SkillDtos.Request("Java","Technical","Description",true));
        assertEquals("Java",created.name());
        var updated=service.update(1L,new SkillDtos.Request("Java","Technical","Updated",true));
        assertEquals("Updated",updated.description());
        service.deactivate(1L);
        assertFalse(s.isActive());
    }
    @Test void rejectsDuplicateAndMissingSkill() {
        SkillRepository r=mock(SkillRepository.class);
        when(r.existsByNameIgnoreCase("Java")).thenReturn(true);
        SkillService service=new SkillService(r);
        assertThrows(ApiException.class,()->service.create(new SkillDtos.Request("Java","Technical","",true)));
        assertThrows(ApiException.class,()->service.get(99L));
    }
    @Test void deactivatesAndRejectsDuplicateUpdate() {
        SkillRepository r=mock(SkillRepository.class);
        Skill s=new Skill(); s.setId(1L); s.setName("Java"); s.setCategory("Technical"); s.setActive(true);
        Skill duplicate=new Skill(); duplicate.setId(2L); duplicate.setName("React");
        when(r.findById(1L)).thenReturn(Optional.of(s));
        when(r.findByNameIgnoreCase("React")).thenReturn(Optional.of(duplicate));
        when(r.save(any(Skill.class))).thenAnswer(i->i.getArgument(0));
        SkillService service=new SkillService(r);
        service.deactivate(1L);
        assertFalse(s.isActive());
        assertThrows(ApiException.class,()->service.update(1L,new SkillDtos.Request("React","Technical","",true)));
    }
}
