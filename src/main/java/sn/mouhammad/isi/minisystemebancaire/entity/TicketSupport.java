package sn.mouhammad.isi.minisystemebancaire.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import sn.mouhammad.isi.minisystemebancaire.enumeration.StatutTicket;

import java.time.LocalDateTime;

@Entity
@Table(name = "tickets_supports")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class TicketSupport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "sujet", nullable = false, length = 100)
    private String sujet;

    @Column(name = "description", nullable = false, length = 1000)
    private String description;

    @Column(name = "date_ouverture", nullable = false)
    private LocalDateTime dateOuverture;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutTicket statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    @ToString.Exclude
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    @ToString.Exclude
    private Admin admin;

    @PrePersist
    public void onCreate(){
        if (dateOuverture == null) dateOuverture = LocalDateTime.now();
    }
    public TicketSupport(String sujet, String description,
                         StatutTicket statut, Client client, Admin admin) {
        this.sujet = sujet;
        this.description = description;
        this.statut = statut;
        this.client = client;
        this.admin = admin;
    }

}
