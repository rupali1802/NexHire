package com.talentbridge.repository;

import com.talentbridge.entity.User;
import com.talentbridge.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByResetToken(String resetToken);

    List<User> findByRole(Role role);

    long countByRole(Role role);

    List<User> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);

    List<User> findByRoleAndFullNameContainingIgnoreCase(Role role, String name);

    Optional<User> findByVerificationToken(String token);

    @Query("SELECT YEAR(u.createdAt), WEEK(u.createdAt), COUNT(u) FROM User u GROUP BY YEAR(u.createdAt), WEEK(u.createdAt) ORDER BY YEAR(u.createdAt) ASC, WEEK(u.createdAt) ASC")
    List<Object[]> countRegistrationsPerWeek();
}
