package ir.guru.reservation.user;

import java.util.Optional;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
interface UserRepository extends CrudRepository<User, UserId> {

    Optional<User> findByUsername(Username username);
}
