package in.vishal.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.vishal.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

}