package ru.skillbox.socialnetwork.account.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.skillbox.socialnetwork.account.entity.AccountEntity;
import java.util.Optional;
import java.util.UUID;

import java.util.List;


@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, UUID>, JpaSpecificationExecutor<AccountEntity> {

    Optional<AccountEntity> findByEmail(String email);
    List<AccountEntity> findByIdIn(List<UUID> ids);

    // Поиск по строке
    @Query("SELECT a FROM AccountEntity a WHERE " +
            "LOWER(a.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(a.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(a.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(a.city) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<AccountEntity> findByQuery(@Param("query") String query);


    // Получить все ID
    @Query("SELECT a.id FROM AccountEntity a")
    List<UUID> findAllIds();
}
