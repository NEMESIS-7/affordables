package org.reynolds.uniaffordables.modules.user.repository;

import org.reynolds.uniaffordables.modules.user.enums.Roles;
import org.reynolds.uniaffordables.modules.user.models.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<Users, UUID> {
    @Query("select u from Users u where u.email = :email or u.phone = :email")
    Optional<Users> findByEmailOrPhone(String email);

    @Query("select u from Users u where u.isEnabled = :isActive")
    List<Users> findByIsActive(Boolean isActive);

    @Query("select u from Users u where u.role = :role")
    List<Users> findByRole(Roles role);

    List<Users> findAllByUserIdIn(List<UUID> userIds);
}
