package com.fitness.UserService.repository;

import com.fitness.UserService.Model.UserModel;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserModel,String> {

    boolean existsByEmail(String email);

    Optional<UserModel> findByEmail(@NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email);
}
