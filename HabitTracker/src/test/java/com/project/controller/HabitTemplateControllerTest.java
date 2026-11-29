package com.project.controller;

import com.project.model.HabitTemplate;
import com.project.service.HabitTemplateService;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import javax.print.attribute.standard.Media;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(HabitTemplateController.class)
@AutoConfigureMockMvc(addFilters = false)
class HabitTemplateControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private HabitTemplateService habitTemplateService;
    @Test
    void getAllHabitTemplates_Success() throws Exception {
        List<HabitTemplate> templates = new ArrayList<>();
        templates.add(new HabitTemplate("Morning Run","FITNESS","HelpCircle","DAILY"));
        when(habitTemplateService.getAllHabitTemplates()).thenReturn(templates);
        mockMvc.perform(get("/api/templates"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Morning Run")));
    }

    @Test
    void getHabitTemplatesByCategory_Success() throws Exception {
        List<HabitTemplate> templates = new ArrayList<>();
        templates.add(new HabitTemplate("Morning Run","FITNESS","HelpCircle","DAILY"));
        when(habitTemplateService.getHabitTemplatesByCategory("fitness")).thenReturn(templates);
        mockMvc.perform(get("/api/templates/category/fitness"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Morning Run")));

    }

}