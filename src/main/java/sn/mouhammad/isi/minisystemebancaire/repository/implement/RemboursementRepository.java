package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.Remboursement;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.IRemboursement;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.util.List;

public class RemboursementRepository implements IRemboursement {
    private EntityManager em;

    public RemboursementRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<Remboursement> getAll() {
        return em.createQuery("from Remboursement", Remboursement.class).getResultList();
    }

    @Override
    public void insert(Remboursement remboursement) {
        this.em.getTransaction().begin();
        this.em.persist(remboursement);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(Remboursement remboursement) {
        this.em.getTransaction().begin();
        this.em.merge(remboursement);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(Remboursement remboursement) {
        this.em.getTransaction().begin();
        this.em.remove(em.contains(remboursement) ? remboursement : em.merge(remboursement));
        this.em.getTransaction().commit();
    }

    @Override
    public Remboursement getById(int id) {
        return em.find(Remboursement.class, id);
    }

    @Override
    public List<Remboursement> getRemboursementsByCreditId(int creditId) {
        return em.createQuery("from Remboursement r where r.credit.id = :creditId", Remboursement.class)
                .setParameter("creditId", creditId)
                .getResultList();
    }
}
