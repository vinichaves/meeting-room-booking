package com.fiap.roombooking.interfaces.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("CRUD de salas e usuários")
class RoomUserCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final LocalDateTime TOMORROW =
            LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.HOURS);

    private String create(String url, String body) throws Exception {
        MvcResult result = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("id").asText();
    }

    @Test
    @DisplayName("CRUD completo de sala: criar, consultar, alterar, excluir")
    void roomCrud() throws Exception {
        String roomId = create("/api/v1/rooms", """
                {"name": "CRUD Room", "location": "Floor 3", "capacity": 6,
                 "resources": ["TV"]}
                """);

        mockMvc.perform(get("/api/v1/rooms/" + roomId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("CRUD Room"));

        mockMvc.perform(put("/api/v1/rooms/" + roomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "CRUD Room Renamed", "location": "Floor 4",
                                 "capacity": 12, "resources": ["TV", "PROJECTOR"]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("CRUD Room Renamed"))
                .andExpect(jsonPath("$.capacity").value(12));

        mockMvc.perform(delete("/api/v1/rooms/" + roomId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/rooms/" + roomId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("CRUD completo de usuário: criar, consultar, alterar, excluir")
    void userCrud() throws Exception {
        String userId = create("/api/v1/users", """
                {"name": "Crud User", "email": "crud@test.com", "role": "USER"}
                """);

        mockMvc.perform(get("/api/v1/users/" + userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("crud@test.com"));

        mockMvc.perform(put("/api/v1/users/" + userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Crud Admin", "email": "crud-new@test.com",
                                 "role": "ADMIN"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("crud-new@test.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"));

        mockMvc.perform(delete("/api/v1/users/" + userId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/users/" + userId))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("sala com reserva futura não pode ser excluída (422)")
    void roomWithBookingCannotBeDeleted() throws Exception {
        String roomId = create("/api/v1/rooms", """
                {"name": "Busy Room", "location": "Floor 5", "capacity": 4, "resources": []}
                """);
        String userId = create("/api/v1/users", """
                {"name": "Busy User", "email": "busy@test.com", "role": "USER"}
                """);
        create("/api/v1/bookings", """
                {"roomId": "%s", "userId": "%s", "start": "%s", "end": "%s"}
                """.formatted(roomId, userId, TOMORROW, TOMORROW.plusHours(1)));

        mockMvc.perform(delete("/api/v1/rooms/" + roomId))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(delete("/api/v1/users/" + userId))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("alterar usuário para email já em uso retorna 400")
    void updateUserWithDuplicateEmail() throws Exception {
        create("/api/v1/users", """
                {"name": "First", "email": "first@test.com", "role": "USER"}
                """);
        String secondId = create("/api/v1/users", """
                {"name": "Second", "email": "second@test.com", "role": "USER"}
                """);

        mockMvc.perform(put("/api/v1/users/" + secondId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Second", "email": "first@test.com", "role": "USER"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
