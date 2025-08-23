package com.invenico.maas.usermanager.repository;

import com.invenico.maas.commons.jpa.BaseRepository;
import com.invenico.maas.usermanager.dto.response.UserResponse;
import com.invenico.maas.usermanager.model.Group;
import com.invenico.maas.usermanager.model.SystemGroups;
import com.invenico.maas.usermanager.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends BaseRepository<User> {
    Optional<User> findByUsername(String username);

    Page<User> findByGroup(Group group, Pageable pageable);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query(value = """
        SELECT u.id AS id, u.first_name AS firstName, u.last_name AS lastName, u.username AS username,
               u.email AS email, u.enabled AS enabled, u.verified AS verified, u.account_non_locked AS accountNonLocked,
               g.id AS groupId, g.name AS groupName, g.description AS groupDescription,
               u.service_provider_id AS serviceProviderId,
               u.date_created as dateCreated,
               CONCAT(u.first_name, ' ', u.last_name) AS name
        FROM user u
        INNER JOIN user_group g ON g.id = u.group_id
        WHERE u.service_provider_id = :serviceProviderId
          AND g.name in (:groups)
        ORDER BY u.date_created DESC
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM user u
        INNER JOIN user_group g ON g.id = u.group_id
        WHERE u.service_provider_id = :serviceProviderId
          AND g.name in (:groups)
        """,
            nativeQuery = true)
    Page<UserResponse> findAllByServiceProviderId(@Param("serviceProviderId") Long serviceProviderId,
                                                  @Param("groups") List<SystemGroups> groups,
                                                  Pageable pageRequest);

    @Query(value = """
            SELECT u.id AS id, u.first_name AS firstName, u.last_name AS lastName, u.username AS username,
                   u.email AS email, u.enabled AS enabled, u.verified AS verified, u.account_non_locked AS accountNonLocked,
                   g.id AS groupId, g.name AS groupName, g.description AS groupDescription,
                   u.service_provider_id AS serviceProviderId,
                   u.date_created as dateCreated,
                   CONCAT(u.first_name, ' ', u.last_name) AS name
            FROM user u
                LEFT JOIN user_group g ON g.id = u.group_id
            ORDER BY u.date_created DESC
            """,
            countQuery = "SELECT COUNT(*) FROM user u",
            nativeQuery = true)
    Page<UserResponse> findAllUsers(Pageable pageable);

    @Query(value = "select u.service_provider_id from user u where u.username =:username", nativeQuery = true)
    Long findServiceProviderIdByUsername(@Param("username") String username);

    @Query(value = """
            SELECT u.*
            FROM user u
                     JOIN member m ON u.id = m.user_id
            WHERE m.mobile_number =:mobileNumber
              AND u.enabled = true limit 1
            """, nativeQuery = true)
    Optional<User> findByMobileNumber(@Param("mobileNumber") String mobileNumber);
}
