package ru.skillbox.socialnetwork.account.authentication;

import org.junit.jupiter.api.Test;
import ru.skillbox.socialnetwork.account.authentication.entities.user.RoleType;
import ru.skillbox.socialnetwork.account.authentication.events.NewUserRegisteredEvent;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class NewUserRegisteredEventTest {

    @Test
    void shouldCreateEventWithAllArgsConstructor() {
        // Given
        UUID id = UUID.randomUUID();
        String email = "test@example.com";
        String password = "password123";
        String lastName = "Ivanov";
        String firstName = "Ivan";
        Set<RoleType> roles = Set.of(RoleType.ROLE_USER);

        // When
        NewUserRegisteredEvent event = new NewUserRegisteredEvent(id, email, password, lastName, firstName, roles);

        // Then
        assertThat(event.getId()).isEqualTo(id);
        assertThat(event.getEmail()).isEqualTo(email);
        assertThat(event.getPassword()).isEqualTo(password);
        assertThat(event.getLastName()).isEqualTo(lastName);
        assertThat(event.getFirstName()).isEqualTo(firstName);
        assertThat(event.getRoles()).isEqualTo(roles);
    }

    @Test
    void shouldCreateEventWithNoArgsConstructor() {
        // When
        NewUserRegisteredEvent event = new NewUserRegisteredEvent();

        // Then
        assertThat(event.getId()).isNull();
        assertThat(event.getEmail()).isNull();
        assertThat(event.getPassword()).isNull();
        assertThat(event.getLastName()).isNull();
        assertThat(event.getFirstName()).isNull();
        assertThat(event.getRoles()).isNull();
    }

    @Test
    void shouldSetAndGetProperties() {
        // Given
        NewUserRegisteredEvent event = new NewUserRegisteredEvent();
        UUID id = UUID.randomUUID();
        Set<RoleType> roles = Set.of(RoleType.ROLE_ADMIN);

        // When
        event.setId(id);
        event.setEmail("admin@example.com");
        event.setPassword("admin123");
        event.setLastName("Petrov");
        event.setFirstName("Petr");
        event.setRoles(roles);

        // Then
        assertThat(event.getId()).isEqualTo(id);
        assertThat(event.getEmail()).isEqualTo("admin@example.com");
        assertThat(event.getPassword()).isEqualTo("admin123");
        assertThat(event.getLastName()).isEqualTo("Petrov");
        assertThat(event.getFirstName()).isEqualTo("Petr");
        assertThat(event.getRoles()).isEqualTo(roles);
    }
}