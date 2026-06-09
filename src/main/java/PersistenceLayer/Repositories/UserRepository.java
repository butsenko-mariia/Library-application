package PersistenceLayer.Repositories;

import PersistenceLayer.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmailLogin(String emailLogin);

    boolean existsByEmailLogin(String emailLogin);
}