package com.ssafy.ssafit.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.ssafit.model.dto.ScheduleDto;
import com.ssafy.ssafit.model.entity.Schedule;
import com.ssafy.ssafit.model.repository.ScheduleRepository;

@Service
@Transactional
public class ScheduleService {
    
    private final ScheduleRepository scheduleRepository;
    
    public ScheduleService(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }
    
    public List<ScheduleDto> getSchedulesByUserId(Long userId) {
        return scheduleRepository.findByUserId(userId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<ScheduleDto> getSchedulesByUserIdAndDate(Long userId, LocalDate date) {
        return scheduleRepository.findByUserIdAndDate(userId, date).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<ScheduleDto> getSchedulesByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return scheduleRepository.findByUserIdAndDateBetween(userId, startDate, endDate).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public ScheduleDto getScheduleById(Long id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        return convertToDto(schedule);
    }
    
    public ScheduleDto createSchedule(ScheduleDto scheduleDto) {
        Schedule schedule = convertToEntity(scheduleDto);
        Schedule savedSchedule = scheduleRepository.save(schedule);
        return convertToDto(savedSchedule);
    }
    
    public ScheduleDto updateSchedule(Long id, ScheduleDto scheduleDto) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        BeanUtils.copyProperties(scheduleDto, schedule, "id", "userId", "createdAt");
        Schedule updatedSchedule = scheduleRepository.save(schedule);
        return convertToDto(updatedSchedule);
    }
    
    public void deleteSchedule(Long id) {
        scheduleRepository.deleteById(id);
    }
    
    public int deleteSchedulesByUserIdDateAndExercise(Long userId, LocalDate date, String exercise) {
        List<Schedule> schedules = scheduleRepository.findByUserIdAndDate(userId, date);
        List<Schedule> matchingSchedules = schedules.stream()
                .filter(s -> s.getExercise().equals(exercise))
                .collect(Collectors.toList());
        
        matchingSchedules.forEach(scheduleRepository::delete);
        return matchingSchedules.size();
    }
    
    public ScheduleDto toggleComplete(Long id) {
        Schedule schedule = scheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));
        schedule.setCompleted(!schedule.getCompleted());
        Schedule updatedSchedule = scheduleRepository.save(schedule);
        return convertToDto(updatedSchedule);
    }
    
    private ScheduleDto convertToDto(Schedule schedule) {
        ScheduleDto dto = new ScheduleDto();
        BeanUtils.copyProperties(schedule, dto);
        return dto;
    }
    
    private Schedule convertToEntity(ScheduleDto dto) {
        Schedule schedule = new Schedule();
        BeanUtils.copyProperties(dto, schedule);
        // completed가 null인 경우 기본값 false로 설정
        if (schedule.getCompleted() == null) {
            schedule.setCompleted(false);
        }
        return schedule;
    }
}
