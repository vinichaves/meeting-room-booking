package com.fiap.roombooking.application.command;

import com.fiap.roombooking.domain.model.Resource;

import java.util.Set;
import java.util.UUID;

public record UpdateRoomCommand(UUID id, String name, String location, int capacity, Set<Resource> resources) {
}
