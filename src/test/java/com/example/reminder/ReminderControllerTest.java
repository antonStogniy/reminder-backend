package com.example.reminder;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.reminder.dto.CreateReminderRequest;
import com.example.reminder.dto.ProfileRequest;
import com.example.reminder.dto.UpdateReminderRequest;
import com.example.reminder.service.ReminderSchedulerService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReminderControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    ReminderSchedulerService schedulerService;

    @Test
    void fullReminderFlowShouldWorkOnlyForAuthenticatedUser() throws Exception {
        doNothing().when(schedulerService).schedule(any());

        LocalDateTime firstRemind = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);
        Long id = createReminder("Buy milk", "Take 2 bottles", firstRemind, "anton-subject");

        mockMvc.perform(get("/api/v1/list")
                        .with(jwt().jwt(jwt -> jwt.subject("anton-subject")))
                        .param("search", "milk")
                        .param("current", "0")
                        .param("total", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].title", is("Buy milk")));

        LocalDateTime updatedRemind = firstRemind.plusHours(2);
        mockMvc.perform(put("/api/v1/reminder/{id}", id)
                        .with(jwt().jwt(jwt -> jwt.subject("anton-subject")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateReminderRequest(
                                "Buy bread", "Take whole-grain bread", updatedRemind))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Buy bread")));

        mockMvc.perform(get("/api/v1/sort")
                        .with(jwt().jwt(jwt -> jwt.subject("anton-subject")))
                        .param("by", "name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title", is("Buy bread")));

        mockMvc.perform(get("/api/v1/filtr")
                        .with(jwt().jwt(jwt -> jwt.subject("anton-subject")))
                        .param("date", updatedRemind.toLocalDate().toString())
                        .param("time", "%02d:%02d".formatted(updatedRemind.getHour(), updatedRemind.getMinute())))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/reminder/delete/{id}", id)
                        .with(jwt().jwt(jwt -> jwt.subject("anton-subject"))))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/list")
                        .with(jwt().jwt(jwt -> jwt.subject("anton-subject"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(0)));
    }

    @Test
    void remindersShouldBeIsolatedByOauth2Subject() throws Exception {
        doNothing().when(schedulerService).schedule(any());

        LocalDateTime remind = LocalDateTime.now().plusDays(2).withSecond(0).withNano(0);
        createReminder("Private", "Only first user can see this", remind, "user-one");

        mockMvc.perform(get("/api/v1/list")
                        .with(jwt().jwt(jwt -> jwt.subject("user-two"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(0)));
    }

    @Test
    void profileShouldStoreNotificationContacts() throws Exception {
        mockMvc.perform(put("/api/v1/profile")
                        .with(jwt().jwt(jwt -> jwt.subject("profile-user")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProfileRequest(
                                "profile@example.com", "123456789"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("profile@example.com")))
                .andExpect(jsonPath("$.telegramChatId", is("123456789")));
    }

    @Test
    void unauthenticatedRequestShouldBeRejected() throws Exception {
        mockMvc.perform(get("/api/v1/list"))
                .andExpect(status().isUnauthorized());
    }

    private Long createReminder(String title, String description, LocalDateTime remind, String subject) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/reminder/create")
                        .with(jwt().jwt(jwt -> jwt.subject(subject)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateReminderRequest(title, description, remind))))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }
}
