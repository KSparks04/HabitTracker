package com.project.controller;

import com.project.dto.HabitDto;
import com.project.dto.HabitLogDto;
import com.project.dto.HabitWeeklyDto;
import com.project.model.User;
import com.project.repository.HabitLogRepository;
import com.project.repository.UserRepository;
import com.project.security.CustomUserDetails;
import com.project.service.HabitLogService;
import com.project.service.HabitService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(HabitLogController.class)
@AutoConfigureMockMvc()
class HabitLogControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private HabitLogService habitLogService;
    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private HabitLogRepository habitLogRepository;

    private String email = "test1@example.com";
    @Test
    void createHabitLog_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        when(habitLogService.addHabitLog(habitDto,email)).thenReturn(habitDto);

        mockMvc.perform(post("/api/habit/log")
                        .with(authentication(auth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(habitDto))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Habit"))
                .andExpect(jsonPath("$.frequency").value("DAILY"));
        verify(habitLogService,times(1)).addHabitLog(habitDto,"test1@example.com");
    }

    @Test
    void getHabitLogs_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        when(habitLogService.findAllHabitLogs(10L,email)).thenReturn(List.of(habitDto));

        mockMvc.perform(get("/api/habit/logs/10")
                        .with(authentication(auth))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Habit"))
                .andExpect(jsonPath("$[0].frequency").value("DAILY"));
        verify(habitLogService,times(1)).findAllHabitLogs(10L,"test1@example.com");

    }

    @Test
    void getRecentHabitLogs_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);

        user.setId(2L);
        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(habitLogService.getRecentHabits(2L)).thenReturn(List.of(habitDto));

        mockMvc.perform(get("/api/habit/logs/recent")
                        .with(authentication(auth))


                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Habit"))
                .andExpect(jsonPath("$[0].frequency").value("DAILY"));
        verify(habitLogService,times(1)).getRecentHabits(2L);
    }

    @Test
    void getCurrentHabitLogs_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        user.setId(2L);
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        habitDto.setHabitId(10L);

        when(habitLogService.calculateCurrentStreak(any(Long.class))).thenReturn(2);

        mockMvc.perform(get("/api/habit/logs/current-streak")
                        .param("habitId","10")
                        .with(authentication(auth))
                        .with(csrf())

                )
                .andExpect(status().isOk())
                .andExpect(content().string("2"));
        verify(habitLogService,times(1)).calculateCurrentStreak(any(Long.class));
    }

    @Test
    void getLongestHabitLogs_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);
        user.setId(2L);

        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setLongestStreak(2);
        habitDto.setId(1L);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(habitLogService.getLongestHabits(2L)).thenReturn(List.of(habitDto));

        mockMvc.perform(get("/api/habit/logs/longest-streak")
                        .with(authentication(auth))
                        .with(csrf())

                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Habit"))
                .andExpect(jsonPath("$[0].frequency").value("DAILY"))
                .andExpect(jsonPath("$[0].longestStreak").value(2));
        verify(habitLogService,times(1)).getLongestHabits(2L);
    }

//    @Test
//    void getLogsForDateRange() {
//    }

    @Test
    void getUserHabitLogs_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);

        user.setId(2L);
        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitWeeklyDto habitDto = new HabitWeeklyDto();
        habitDto.setTitle("Test Habit");
        LocalDateTime end =  LocalDateTime.now();
        LocalDateTime start =  LocalDateTime.now().minusDays(1);
        habitDto.setId(1L);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(habitLogService.getHabitsAndLogs(
                eq(2L),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(habitDto));

        mockMvc.perform(get("/api/habits/weekly")
                        .param("startDate", start.toString())
                        .param("endDate", end.toString())
                        .with(authentication(auth))
                        .with(csrf())

                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Habit"));
        verify(habitLogService,times(1)).getHabitsAndLogs(
                eq(2L),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    void getHabitsWeek_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);

        user.setId(2L);
        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        LocalDateTime end =  LocalDateTime.now();
        LocalDateTime start =  LocalDateTime.now().minusDays(1);
        habitDto.setId(1L);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(habitLogService.getHabitsLogsWeek(
                eq(2L),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(habitDto));

        mockMvc.perform(get("/api/habits/week/completed")
                        .param("startDate", start.toString())
                        .param("endDate", end.toString())
                        .with(authentication(auth))
                        .with(csrf())

                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Habit"));
        verify(habitLogService,times(1)).getHabitsLogsWeek(
                eq(2L),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    void updateUserHabitLogs_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        habitDto.setHabitId(10L);
        LocalDateTime date =  LocalDateTime.now();
        doNothing().when(habitLogService).toggleLogForDate(any(String.class),any(Long.class), any(String.class));

        mockMvc.perform(post("/api/habits/logs/10/toggle")
                        .param("date", date.toString())
                        .with(authentication(auth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(habitDto))
                )
                .andExpect(status().isOk());
        verify(habitLogService,times(1)).toggleLogForDate(any(String.class),any(Long.class), any(String.class));

    }

    @Test
    void getHabitLogNotes_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        habitDto.setHabitId(10L);
        LocalDateTime date =  LocalDateTime.now();
        habitDto.setCompletedDate(date);
        when(habitLogService.getHabitLogByDate(any(String.class),any(Long.class), any(String.class))).thenReturn(habitDto);

        mockMvc.perform(get("/api/habits/logs/notes/10/find")
                        .param("date", String.valueOf(date))
                        .with(authentication(auth))
                        .with(csrf())

                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Habit"))
                .andExpect(jsonPath("$.frequency").value("DAILY"));
        verify(habitLogService,times(1)).getHabitLogByDate(any(String.class),any(Long.class), any(String.class));

    }

    @Test
    void addNotes_Success() throws Exception {
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        HabitLogDto habitDto = new HabitLogDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        habitDto.setHabitId(10L);
        LocalDateTime date =  LocalDateTime.now();
        doNothing().when(habitLogService).addLogNote(any(HabitLogDto.class),any(String.class));

        mockMvc.perform(post("/api/habits/logs/notes/create")
                        .with(authentication(auth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(habitDto))
                )
                .andExpect(status().isOk());
        verify(habitLogService,times(1)).addLogNote(any(HabitLogDto.class),any(String.class));

    }
}