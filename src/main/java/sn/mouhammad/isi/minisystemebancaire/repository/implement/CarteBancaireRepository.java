package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.CarteBancaire;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.ICarteBancaire;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.util.List;

public class CarteBancaireRepository implements ICarteBancaire {
    private EntityManager em;

    public CarteBancaireRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<CarteBancaire> getAll() {
        return em.createQuery("from CarteBancaire", CarteBancaire.class).getResultList();
    }

    @Override
    public void insert(CarteBancaire carte) {
        this.em.getTransaction().begin();
        this.em.persist(carte);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(CarteBancaire carte) {
        this.em.getTransaction().begin();
        this.em.merge(carte);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(CarteBancaire carte) {
        this.em.getTransaction().begin();
        this.em.remove(em.contains(carte) ? carte : em.merge(carte));
        this.em.getTransaction().commit();
    }

    @Override
    public CarteBancaire getById(int id) {
        return em.find(CarteBancaire.class, id);
    }

    @Override
    public List<CarteBancaire> getCartesByCompteId(int compteId) {
        return em.createQuery("from CarteBancaire c where c.compte.id = :compteId", CarteBancaire.class)
                .setParameter("compteId", compteId)
                .getResultList();
    }

    @Override
    public CarteBancaire getCarteByNumero(String numero) {
        try {
            return em.createQuery("from CarteBancaire c where c.numero = :numero", CarteBancaire.class)
                    .setParameter("numero", numero)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }
}
