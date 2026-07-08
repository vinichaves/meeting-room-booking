package com.fiap.roombooking.domain.model;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Usuário do sistema. Mudanças de estado passam por {@link #update},
 * garantindo os invariantes.
 */
public class User {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UUID id;
    private String name;
    private String email;
    private Role role;

    private User(UUID id, String name, String email, Role role) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        applyDetails(name, email, role);
    }

    public static User create(String name, String email, Role role) {
        return new User(UUID.randomUUID(), name, email, role);
    }

    public static User restore(UUID id, String name, String email, Role role) {
        return new User(id, name, email, role);
    }

    public void update(String name, String email, Role role) {
        applyDetails(name, email, role);
    }

    private void applyDetails(String name, String email, Role role) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome do usuário não pode ser vazio");
        }
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Email inválido");
        }
        this.name = name.trim();
        this.email = email.trim().toLowerCase();
        this.role = Objects.requireNonNull(role, "role must not be null");
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }
}
