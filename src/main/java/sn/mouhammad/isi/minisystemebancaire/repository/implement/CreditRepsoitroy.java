package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.Credit;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.ICredit;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.util.List;

public class CreditRepsoitroy implements ICredit {
    private EntityManager em;

    public CreditRepsoitroy() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<Credit> getAll() {
        return em.createQuery("from Credit", Credit.class).getResultList();
    }

    @Override
    public void insert(Credit credit) {
        this.em.getTransaction().begin();
        this.em.persist(credit);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(Credit credit) {
        this.em.getTransaction().begin();
        this.em.merge(credit);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(Credit credit) {
        this.em.getTransaction().begin();
        this.em.remove(em.contains(credit) ? credit : em.merge(credit));
        this.em.getTransaction().commit();
    }

    @Override
    public Credit getById(int id) {
        return em.find(Credit.class, id);
    }

    @Override
    public List<Credit> getCreditsByClientId(int clientId) {
        return em.createQuery("from Credit c where c.client.id = :clientId", Credit.class)
                .setParameter("clientId", clientId)
                .getResultList();
    }
}
