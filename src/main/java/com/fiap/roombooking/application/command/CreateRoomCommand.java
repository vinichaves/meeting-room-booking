package com.fiap.roombooking.application.command;

import com.fiap.roombooking.domain.model.Resource;

import java.util.Set;

public record CreateRoomCommand(String name, String location, int capacity, Set<Resource> resources) {
}
