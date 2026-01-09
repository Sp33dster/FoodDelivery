package pl.speedster.training.food.repository;

import pl.speedster.training.food.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserNameAndPassword(String userName, String password);

    Optional<Customer> findByUserName(String userName);
}