package com.parihara.parihara.repository;

import com.parihara.parihara.enums.UserRole;
import com.parihara.parihara.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<Users, UUID> {
    Users findByPhoneNumber(String phoneNumber);

    Users findByUserName(String userName);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByEmailId(String emailId);

    boolean existsByUserName(String userName);

    long countByRole(UserRole role);
}
