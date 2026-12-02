package com.example.api.repository;

import com.example.api.model.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminRepository extends JpaRepository<Admin, String> {

    Admin findAdminByUsername(String username);

    boolean existsByUsername(String username);

    Admin findAdminByEmail(String email);

    boolean existsAdminByRoles(String roles);

}
