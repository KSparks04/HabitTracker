package com.project.controller;

import com.project.dto.HabitDto;
import com.project.model.User;
import com.project.security.CustomUserDetails;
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

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HabitController.class)
@AutoConfigureMockMvc()
class HabitControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private HabitService habitService;


    @Test
    void getUserHabits_Success()throws Exception{
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        HabitDto habitDto = new HabitDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        when(habitService.getHabitsForUser("test1@example.com")).thenReturn(List.of(habitDto));
        mockMvc.perform(get("/api/habits")
                .with(authentication(auth)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Test Habit"))
                .andExpect(jsonPath("$[0].frequency").value("DAILY"));
        verify(habitService,times(1)).getHabitsForUser("test1@example.com");
    }
    @Test
    void createUserHabits_Success()throws Exception{
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        HabitDto habitDto = new HabitDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        when(habitService.createHabitForUser(habitDto,"test1@example.com")).thenReturn(habitDto);
        mockMvc.perform(post("/api/habits")
                                .with(authentication(auth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(habitDto))
                        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Habit"))
                .andExpect(jsonPath("$.frequency").value("DAILY"));
        verify(habitService,times(1)).createHabitForUser(habitDto,"test1@example.com");
    }
    @Test
    void updateUserHabits_Success()throws Exception{
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        HabitDto habitDto = new HabitDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        when(habitService.updateHabitForUser(habitDto,"test1@example.com")).thenReturn(habitDto);
        mockMvc.perform(put("/api/habits")
                        .with(authentication(auth))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(habitDto))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Habit"))
                .andExpect(jsonPath("$.frequency").value("DAILY"));
        verify(habitService,times(1)).updateHabitForUser(habitDto,"test1@example.com");

    }
    @Test
    void  deleteUserHabits_Success()throws Exception{
        User user = new User("test1","test1@example.com","Password12!");
        CustomUserDetails customUser = new CustomUserDetails(user);


        var auth = new UsernamePasswordAuthenticationToken(
                customUser,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        HabitDto habitDto = new HabitDto();
        habitDto.setTitle("Test Habit");
        habitDto.setFrequency("DAILY");
        habitDto.setId(1L);
        when(habitService.deleteHabitForUser(1L,"test1@example.com")).thenReturn("Success");
        mockMvc.perform(delete("/api/habits/1")
                        .with(authentication(auth))
                        .with(csrf())

                )
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Success")));

        verify(habitService,times(1)).deleteHabitForUser(1L,"test1@example.com");

    }



}