package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.FraisBancaire;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.IFraisBancaire;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.time.LocalDateTime;
import java.util.List;

public class FraisBancaireRepository implements IFraisBancaire {
    private EntityManager em;

    public FraisBancaireRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<FraisBancaire> getAll() {
        return em.createQuery("from FraisBancaire", FraisBancaire.class).getResultList();
    }

    @Override
    public void insert(FraisBancaire frais) {
        this.em.getTransaction().begin();
        this.em.persist(frais);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(FraisBancaire frais) {
        this.em.getTransaction().begin();
        this.em.merge(frais);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(FraisBancaire frais) {
        this.em.getTransaction().begin();
        this.em.remove(em.contains(frais) ? frais : em.merge(frais));
        this.em.getTransaction().commit();
    }

    @Override
    public FraisBancaire getById(int id) {
        return em.find(FraisBancaire.class, id);
    }

    @Override
    public List<FraisBancaire> getFraisByDateRange(LocalDateTime start, LocalDateTime end) {
        return em.createQuery("from FraisBancaire f where f.dateApplication between :start and :end", FraisBancaire.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }
}
