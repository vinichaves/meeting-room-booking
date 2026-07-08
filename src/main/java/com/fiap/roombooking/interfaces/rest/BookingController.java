package com.fiap.roombooking.interfaces.rest;

import com.fiap.roombooking.application.usecase.CancelBookingUseCase;
import com.fiap.roombooking.application.usecase.CreateBookingUseCase;
import com.fiap.roombooking.application.usecase.ListBookingsUseCase;
import com.fiap.roombooking.application.usecase.RescheduleBookingUseCase;
import com.fiap.roombooking.interfaces.rest.dto.BookingResponse;
import com.fiap.roombooking.interfaces.rest.dto.CreateBookingRequest;
import com.fiap.roombooking.interfaces.rest.dto.RescheduleBookingRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@Tag(name = "Reservas", description = "Ciclo de vida da reserva: criar, reagendar, cancelar, listar")
public class BookingController {

    private final CreateBookingUseCase createBooking;
    private final RescheduleBookingUseCase rescheduleBooking;
    private final CancelBookingUseCase cancelBooking;
    private final ListBookingsUseCase listBookings;

    public BookingController(CreateBookingUseCase createBooking,
                             RescheduleBookingUseCase rescheduleBooking,
                             CancelBookingUseCase cancelBooking,
                             ListBookingsUseCase listBookings) {
        this.createBooking = createBooking;
        this.rescheduleBooking = rescheduleBooking;
        this.cancelBooking = cancelBooking;
        this.listBookings = listBookings;
    }

    @PostMapping
    @Operation(summary = "Reservar uma sala", description = "Retorna 409 quando a sala já está reservada no período")
    public ResponseEntity<BookingResponse> create(@Valid @RequestBody CreateBookingRequest request) {
        BookingResponse response = BookingResponse.from(createBooking.execute(request.toCommand()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar reservas", description = "Filtre por userId ou omita para a visão de administrador")
    public List<BookingResponse> list(@RequestParam(required = false) UUID userId) {
        return listBookings.execute(userId).stream().map(BookingResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhar uma reserva pelo id")
    public BookingResponse findById(@PathVariable UUID id) {
        return BookingResponse.from(listBookings.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Reagendar uma reserva")
    public BookingResponse reschedule(@PathVariable UUID id,
                                      @Valid @RequestBody RescheduleBookingRequest request) {
        return BookingResponse.from(rescheduleBooking.execute(request.toCommand(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar uma reserva")
    public ResponseEntity<Void> cancel(@PathVariable UUID id) {
        cancelBooking.execute(id);
        return ResponseEntity.noContent().build();
    }
}
