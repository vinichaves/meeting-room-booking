package com.fiap.roombooking.infrastructure.config;

import com.fiap.roombooking.domain.model.Resource;
import com.fiap.roombooking.domain.model.Role;
import com.fiap.roombooking.domain.model.Room;
import com.fiap.roombooking.domain.model.User;
import com.fiap.roombooking.domain.repository.RoomRepository;
import com.fiap.roombooking.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.EnumSet;

/**
 * Popula dados de demonstração em um banco vazio para a API ser usável
 * logo após subir. Desativado nos testes.
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public DataSeeder(RoomRepository roomRepository, UserRepository userRepository) {
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (!roomRepository.findAll().isEmpty()) {
            return;
        }

        roomRepository.save(Room.create("Aquário", "1º andar - Ala Norte", 8,
                EnumSet.of(Resource.TV, Resource.WHITEBOARD, Resource.AIR_CONDITIONING)));
        roomRepository.save(Room.create("Auditório", "Térreo", 40,
                EnumSet.of(Resource.PROJECTOR, Resource.VIDEO_CONFERENCE, Resource.PHONE)));
        roomRepository.save(Room.create("War Room", "2º andar - Ala Sul", 12,
                EnumSet.of(Resource.PROJECTOR, Resource.WHITEBOARD, Resource.VIDEO_CONFERENCE)));

        User admin = userRepository.save(
                User.create("Admin", "admin@company.com", Role.ADMIN));
        User user = userRepository.save(
                User.create("Vinicius", "vinicius@company.com", Role.USER));

        log.info("Demo data seeded: 3 rooms, admin={}, user={}", admin.getId(), user.getId());
    }
}
