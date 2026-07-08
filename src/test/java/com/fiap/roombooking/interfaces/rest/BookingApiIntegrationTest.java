package com.fiap.roombooking.interfaces.rest;

import com.fasterxml.jackson.databind.JsonNode;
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
@DisplayName("Fluxo completo da API de reservas")
class BookingApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final LocalDateTime TOMORROW =
            LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.HOURS);

    private String createUser(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Test User", "email": "%s", "role": "USER"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private String createRoom(String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s", "location": "Floor 1", "capacity": 10,
                                 "resources": ["PROJECTOR", "WHITEBOARD"]}
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private String createBooking(String roomId, String userId,
                                 LocalDateTime start, LocalDateTime end) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"roomId": "%s", "userId": "%s", "start": "%s", "end": "%s"}
                                """.formatted(roomId, userId, start, end)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andReturn();
        return readId(result);
    }

    private String readId(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asText();
    }

    @Test
    @DisplayName("deve completar o ciclo de vida da reserva")
    void fullBookingLifecycle() throws Exception {
        String userId = createUser("lifecycle@test.com");
        String roomId = createRoom("Lifecycle Room");

        // criar
        String bookingId = createBooking(roomId, userId, TOMORROW, TOMORROW.plusHours(1));

        // reserva conflitante é rejeitada com 409
        mockMvc.perform(post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"roomId": "%s", "userId": "%s", "start": "%s", "end": "%s"}
                                """.formatted(roomId, userId,
                                TOMORROW.plusMinutes(30), TOMORROW.plusHours(2))))
                .andExpect(status().isConflict());

        // reagendar
        mockMvc.perform(put("/api/v1/bookings/" + bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"start": "%s", "end": "%s"}
                                """.formatted(TOMORROW.plusHours(3), TOMORROW.plusHours(4))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // cancelar
        mockMvc.perform(delete("/api/v1/bookings/" + bookingId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/bookings/" + bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // cancelar duas vezes viola regra de negócio -> 422
        mockMvc.perform(delete("/api/v1/bookings/" + bookingId))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("sala reservada não deve aparecer como disponível no período")
    void availabilityReflectsBookings() throws Exception {
        String userId = createUser("availability@test.com");
        String roomId = createRoom("Availability Room");

        LocalDateTime start = TOMORROW.plusDays(1);
        createBooking(roomId, userId, start, start.plusHours(1));

        mockMvc.perform(get("/api/v1/rooms/available")
                        .param("start", start.toString())
                        .param("end", start.plusHours(1).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')]".formatted(roomId)).doesNotExist());

        // disponível novamente fora do período reservado
        mockMvc.perform(get("/api/v1/rooms/available")
                        .param("start", start.plusHours(2).toString())
                        .param("end", start.plusHours(3).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '%s')]".formatted(roomId)).exists());
    }

    @Test
    @DisplayName("deve rejeitar reserva no passado com 422")
    void rejectsPastBooking() throws Exception {
        String userId = createUser("past@test.com");
        String roomId = createRoom("Past Room");

        mockMvc.perform(post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"roomId": "%s", "userId": "%s", "start": "%s", "end": "%s"}
                                """.formatted(roomId, userId,
                                LocalDateTime.now().minusDays(1),
                                LocalDateTime.now().minusDays(1).plusHours(1))))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("deve rejeitar payload inválido com 400 e erros por campo")
    void rejectsInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/v1/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "location": "", "capacity": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());
    }

    @Test
    @DisplayName("reserva inexistente retorna 404")
    void unknownBookingReturns404() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }
}
