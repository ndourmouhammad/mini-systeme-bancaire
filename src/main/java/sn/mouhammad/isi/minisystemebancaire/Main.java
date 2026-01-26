package sn.mouhammad.isi.minisystemebancaire;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

public class Main {

    public static void main(String[] args) {
        // Recuperation de l'entityManagerFactory
        EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();

        // Création d'un EntityManager (pas obligatoire pour juste créer les tables,
        // mais utile si tu veux tester une insertion)
        EntityManager em = emf.createEntityManager();
        System.out.println("✅ Base de données initialisée, tables créées si elles n'existaient pas.");
        // Exemple : tester une transaction vide pour forcer Hibernate à se connecter
        em.getTransaction().begin();
        em.getTransaction().commit();

        // Fermeture
        em.close();
        JPAUtil.shutdown();
    }
}
