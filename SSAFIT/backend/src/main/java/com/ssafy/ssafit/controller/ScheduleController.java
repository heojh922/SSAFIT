package com.ssafy.ssafit.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.ssafy.ssafit.model.dto.ScheduleDto;
import com.ssafy.ssafit.model.dto.UserDto;
import com.ssafy.ssafit.service.ScheduleService;

@RestController
@RequestMapping("/schedules")
public class ScheduleController {
    
    private final ScheduleService scheduleService;
    
    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }
    
    @GetMapping
    public ResponseEntity<?> getSchedules(
            @SessionAttribute(name = "loginUser", required = false) UserDto loginUser) {
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        List<ScheduleDto> schedules = scheduleService.getSchedulesByUserId(loginUser.getId());
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/date/{date}")
    public ResponseEntity<?> getSchedulesByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @SessionAttribute(name = "loginUser", required = false) UserDto loginUser) {
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        List<ScheduleDto> schedules = scheduleService.getSchedulesByUserIdAndDate(loginUser.getId(), date);
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getSchedulesByUserId(
            @PathVariable Long userId,
            @SessionAttribute(name = "loginUser", required = false) UserDto loginUser) {
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        // 본인의 스케줄만 조회 가능
        if (!userId.equals(loginUser.getId())) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "권한이 없습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        List<ScheduleDto> schedules = scheduleService.getSchedulesByUserId(userId);
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/range")
    public ResponseEntity<?> getSchedulesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @SessionAttribute(name = "loginUser", required = false) UserDto loginUser) {
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        List<ScheduleDto> schedules = scheduleService.getSchedulesByUserIdAndDateRange(
                loginUser.getId(), startDate, endDate);
        return ResponseEntity.ok(schedules);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ScheduleDto> getScheduleById(@PathVariable Long id) {
        return ResponseEntity.ok(scheduleService.getScheduleById(id));
    }
    
    @PostMapping
    public ResponseEntity<?> createSchedule(
            @RequestBody ScheduleDto scheduleDto,
            @SessionAttribute(name = "loginUser", required = false) UserDto loginUser) {
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        scheduleDto.setUserId(loginUser.getId());
        ScheduleDto created = scheduleService.createSchedule(scheduleDto);
        return ResponseEntity.ok(created);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSchedule(
            @PathVariable Long id,
            @RequestBody ScheduleDto scheduleDto,
            @SessionAttribute(name = "loginUser", required = false) UserDto loginUser) {
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        ScheduleDto existing = scheduleService.getScheduleById(id);
        if (!existing.getUserId().equals(loginUser.getId())) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "권한이 없습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        
        ScheduleDto updated = scheduleService.updateSchedule(id, scheduleDto);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSchedule(
            @PathVariable Long id,
            @SessionAttribute(name = "loginUser", required = false) UserDto loginUser) {
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        ScheduleDto existing = scheduleService.getScheduleById(id);
        if (!existing.getUserId().equals(loginUser.getId())) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "권한이 없습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        
        scheduleService.deleteSchedule(id);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> toggleScheduleComplete(
            @PathVariable Long id,
            @SessionAttribute(name = "loginUser", required = false) UserDto loginUser) {
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        ScheduleDto existing = scheduleService.getScheduleById(id);
        if (!existing.getUserId().equals(loginUser.getId())) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "권한이 없습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        
        ScheduleDto updated = scheduleService.toggleComplete(id);
        return ResponseEntity.ok(updated);
    }
}
