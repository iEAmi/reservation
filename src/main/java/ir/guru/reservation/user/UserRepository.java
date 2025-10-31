package ir.guru.reservation.user;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
interface UserRepository extends CrudRepository<User, UserId> {

    Optional<User> findByUsername(Username username);
}
