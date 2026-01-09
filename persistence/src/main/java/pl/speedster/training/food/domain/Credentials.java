package pl.speedster.training.food.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;

@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
public class Credentials {
    @Column(nullable = false)
    private String userName;
    @Column(nullable = false)
    private String password;

    public Credentials(String userName, String password) {
        this.userName = userName;
        this.password = password;
    }
}
