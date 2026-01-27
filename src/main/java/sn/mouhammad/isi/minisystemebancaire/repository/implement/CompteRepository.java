package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.Compte;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.ICompte;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.util.List;

public class CompteRepository implements ICompte {
    private EntityManager em;

    public CompteRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<Compte> getAll() {
        return em.createQuery("from Compte", Compte.class).getResultList();
    }

    @Override
    public void insert(Compte compte) {
        this.em.getTransaction().begin();
        this.em.persist(compte);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(Compte compte) {
        this.em.getTransaction().begin();
        this.em.merge(compte);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(Compte compte) {
        this.em.getTransaction().begin();
        this.em.remove(em.contains(compte) ? compte : em.merge(compte));
        this.em.getTransaction().commit();
    }

    @Override
    public Compte getById(int id) {
        return em.find(Compte.class, id);
    }

    @Override
    public List<Compte> getComptesByClientId(int clientId) {
        return em.createQuery("from Compte c where c.client.id = :clientId", Compte.class)
                .setParameter("clientId", clientId)
                .getResultList();
    }

    @Override
    public Compte getCompteByNumero(String numero) {
        try {
            return em.createQuery("from Compte c where c.numero = :numero", Compte.class)
                    .setParameter("numero", numero)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}
