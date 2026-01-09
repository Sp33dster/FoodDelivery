package pl.speedster.training.food.services;

import pl.speedster.training.food.domain.Customer;
import pl.speedster.training.food.service.FoodDeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;

@RequiredArgsConstructor
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final FoodDeliveryService foodDeliveryService;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.isBlank()){
            throw new UsernameNotFoundException("Username is empty");
        }
        Customer customer = foodDeliveryService.findCustomerUserByUserName(username)
                .orElseThrow(() -> new UsernameNotFoundException("Username not found: " + username));

        return mapToUserDetails(customer);
    }

    private UserDetails mapToUserDetails(Customer customer) {
        List<GrantedAuthority> authorities = defaultAuthorities();

        return User.withUsername(customer.getUserName())
                .password(customer.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }

    private List<GrantedAuthority> defaultAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }
}
