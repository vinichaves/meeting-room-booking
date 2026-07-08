package com.fiap.roombooking.interfaces.rest;

import com.fiap.roombooking.application.usecase.CreateUserUseCase;
import com.fiap.roombooking.application.usecase.DeleteUserUseCase;
import com.fiap.roombooking.application.usecase.ListUsersUseCase;
import com.fiap.roombooking.application.usecase.UpdateUserUseCase;
import com.fiap.roombooking.interfaces.rest.dto.CreateUserRequest;
import com.fiap.roombooking.interfaces.rest.dto.UpdateUserRequest;
import com.fiap.roombooking.interfaces.rest.dto.UserResponse;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Usuários", description = "Cadastro e listagem de usuários")
public class UserController {

    private final CreateUserUseCase createUser;
    private final ListUsersUseCase listUsers;
    private final UpdateUserUseCase updateUser;
    private final DeleteUserUseCase deleteUser;

    public UserController(CreateUserUseCase createUser,
                          ListUsersUseCase listUsers,
                          UpdateUserUseCase updateUser,
                          DeleteUserUseCase deleteUser) {
        this.createUser = createUser;
        this.listUsers = listUsers;
        this.updateUser = updateUser;
        this.deleteUser = deleteUser;
    }

    @PostMapping
    @Operation(summary = "Cadastrar um novo usuário")
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = UserResponse.from(createUser.execute(request.toCommand()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar todos os usuários")
    public List<UserResponse> list() {
        return listUsers.execute().stream().map(UserResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhar um usuário pelo id")
    public UserResponse findById(@PathVariable UUID id) {
        return UserResponse.from(listUsers.findById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Alterar um usuário")
    public UserResponse update(@PathVariable UUID id,
                               @Valid @RequestBody UpdateUserRequest request) {
        return UserResponse.from(updateUser.execute(request.toCommand(id)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir um usuário",
            description = "Retorna 422 se o usuário possui reservas confirmadas futuras")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteUser.execute(id);
        return ResponseEntity.noContent().build();
    }
}
