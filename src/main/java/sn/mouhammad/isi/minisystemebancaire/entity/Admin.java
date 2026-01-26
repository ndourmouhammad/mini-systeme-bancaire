package sn.mouhammad.isi.minisystemebancaire.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import sn.mouhammad.isi.minisystemebancaire.enumeration.RoleAdmin;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "admins")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private RoleAdmin role;

    @OneToMany(mappedBy = "admin", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<TicketSupport> ticketSupports = new ArrayList<>();

    public Admin(String username, String password, RoleAdmin role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

}
