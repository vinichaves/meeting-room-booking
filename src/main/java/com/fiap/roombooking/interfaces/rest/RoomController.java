package com.fiap.roombooking.interfaces.rest;

import com.fiap.roombooking.application.usecase.CreateRoomUseCase;
import com.fiap.roombooking.application.usecase.DeleteRoomUseCase;
import com.fiap.roombooking.application.usecase.FindAvailableRoomsUseCase;
import com.fiap.roombooking.application.usecase.ListRoomsUseCase;
import com.fiap.roombooking.application.usecase.UpdateRoomUseCase;
import com.fiap.roombooking.interfaces.rest.dto.CreateRoomRequest;
import com.fiap.roombooking.interfaces.rest.dto.RoomResponse;
import com.fiap.roombooking.interfaces.rest.dto.UpdateRoomRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rooms")
@Tag(name = "Salas", description = "Gestão de salas (admin) e disponibilidade")
public class RoomController {

    private final CreateRoomUseCase createRoom;
    private final ListRoomsUseCase listRooms;
    private final UpdateRoomUseCase updateRoom;
    private final DeleteRoomUseCase deleteRoom;
    private final FindAvailableRoomsUseCase findAvailableRooms;

    public RoomController(CreateRoomUseCase createRoom,
                          ListRoomsUseCase listRooms,
                          UpdateRoomUseCase updateRoom,
                          DeleteRoomUseCase deleteRoom,
                          FindAvailableRoomsUseCase findAvailableRooms) {
        this.createRoom = createRoom;
        this.listRooms = listRooms;
        this.updateRoom = updateRoom;
        this.deleteRoom = deleteRoom;
        this.findAvailableRooms = findAvailableRooms;
    }

    @PostMapping
    @Operation(summary = "Cadastrar uma nova sala")
    public ResponseEntity<RoomResponse> create(@Valid @RequestBody CreateRoomRequest request) {
        RoomResponse response = RoomResponse.from(createRoom.execute(request.toCommand()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar todas as salas")
    public List<RoomResponse> list() {
        return listRooms.execute().stream().map(RoomResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhar uma sala pelo id")
    public RoomResponse findById(@PathVariable UUID id) {
        return RoomResponse.from(listRooms.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Alterar uma sala")
    public RoomResponse update(@PathVariable UUID id,
                               @Valid @RequestBody UpdateRoomRequest request) {
        return RoomResponse.from(updateRoom.execute(request.toCommand(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir uma sala",
            description = "Retorna 422 se a sala possui reservas confirmadas futuras")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteRoom.execute(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/available")
    @Operation(summary = "Listar salas disponíveis em um período")
    public List<RoomResponse> available(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        return findAvailableRooms.execute(start, end).stream().map(RoomResponse::from).toList();
    }
}
