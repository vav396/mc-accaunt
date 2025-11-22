package ru.skillbox.socialnetwork.account.authentication;

import org.junit.jupiter.api.Test;
import ru.skillbox.socialnetwork.account.authentication.entities.user.RoleType;

import static org.assertj.core.api.Assertions.assertThat;

class RoleTypeTest {

    @Test
    void shouldHaveRoleUser() {
        assertThat(RoleType.ROLE_USER).isNotNull();
        assertThat(RoleType.ROLE_USER.name()).isEqualTo("ROLE_USER");
    }

    @Test
    void shouldHaveRoleAdmin() {
        assertThat(RoleType.ROLE_ADMIN).isNotNull();
        assertThat(RoleType.ROLE_ADMIN.name()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void shouldReturnAllValues() {
        RoleType[] values = RoleType.values();

        assertThat(values).hasSize(2);
        assertThat(values).contains(RoleType.ROLE_USER, RoleType.ROLE_ADMIN);
    }

    @Test
    void shouldValueOfWorkCorrectly() {
        assertThat(RoleType.valueOf("ROLE_USER")).isEqualTo(RoleType.ROLE_USER);
        assertThat(RoleType.valueOf("ROLE_ADMIN")).isEqualTo(RoleType.ROLE_ADMIN);
    }
}