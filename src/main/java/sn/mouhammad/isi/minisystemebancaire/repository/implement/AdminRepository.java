package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.Admin;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.IAdmin;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.util.List;

public class AdminRepository implements IAdmin {
    private EntityManager em;

    public AdminRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<Admin> getAll() {
        return em.createQuery("from Admin", Admin.class).getResultList();
    }

    @Override
    public void insert(Admin admin) {
        this.em.getTransaction().begin();
        this.em.persist(admin);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(Admin admin) {
        this.em.getTransaction().begin();
        this.em.merge(admin);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(Admin admin) {
        this.em.getTransaction().begin();
        this.em.remove(em.contains(admin) ? admin : em.merge(admin));
        this.em.getTransaction().commit();
    }

    @Override
    public Admin getById(int id) {
        return em.find(Admin.class, id);
    }
}
