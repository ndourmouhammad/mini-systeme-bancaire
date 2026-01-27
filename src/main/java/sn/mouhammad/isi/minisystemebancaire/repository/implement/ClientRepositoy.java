package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.Client;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.ICrud;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.util.List;

public class ClientRepositoy implements ICrud<Client> {
    private EntityManager em;

    public ClientRepositoy(){
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }
    @Override
    public List<Client> getAll() {
        return em.createQuery("from Client", Client.class).getResultList();
    }

    @Override
    public void insert(Client client) {
        this.em.getTransaction().begin();
        this.em.persist(client);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(Client client) {
        this.em.getTransaction().begin();
        this.em.merge(client);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(Client client) {
        this.em.getTransaction().begin();
        this.em.remove(client);
        this.em.getTransaction().commit();
    }

    @Override
    public Client getById(int id) {
        return em.find(Client.class, id);
    }
}
