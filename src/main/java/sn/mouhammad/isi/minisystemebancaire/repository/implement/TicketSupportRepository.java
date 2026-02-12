package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.TicketSupport;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.ITicketSupport;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.util.List;

public class TicketSupportRepository implements ITicketSupport {
    private EntityManager em;

    public TicketSupportRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<TicketSupport> getAll() {
        return em.createQuery("from TicketSupport", TicketSupport.class).getResultList();
    }

    @Override
    public void insert(TicketSupport ticket) {
        this.em.getTransaction().begin();
        this.em.persist(ticket);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(TicketSupport ticket) {
        this.em.getTransaction().begin();
        this.em.merge(ticket);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(TicketSupport ticket) {
        this.em.getTransaction().begin();
        this.em.remove(em.contains(ticket) ? ticket : em.merge(ticket));
        this.em.getTransaction().commit();
    }

    @Override
    public TicketSupport getById(int id) {
        return em.find(TicketSupport.class, id);
    }

    @Override
    public List<TicketSupport> getTicketsByClientId(int clientId) {
        return em.createQuery("from TicketSupport t where t.client.id = :clientId", TicketSupport.class)
                .setParameter("clientId", clientId)
                .getResultList();
    }
}
