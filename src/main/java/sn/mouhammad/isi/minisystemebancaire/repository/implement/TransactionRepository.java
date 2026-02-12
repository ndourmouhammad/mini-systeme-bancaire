package sn.mouhammad.isi.minisystemebancaire.repository.implement;

import jakarta.persistence.EntityManager;
import sn.mouhammad.isi.minisystemebancaire.entity.Transaction;
import sn.mouhammad.isi.minisystemebancaire.repository.interfaces.ITransaction;
import sn.mouhammad.isi.minisystemebancaire.utils.JPAUtil;

import java.time.LocalDateTime;
import java.util.List;

public class TransactionRepository implements ITransaction {
    private EntityManager em;

    public TransactionRepository() {
        this.em = JPAUtil.getEntityManagerFactory().createEntityManager();
    }

    @Override
    public List<Transaction> getAll() {
        return em.createQuery("from Transaction", Transaction.class).getResultList();
    }

    @Override
    public void insert(Transaction transaction) {
        this.em.getTransaction().begin();
        this.em.persist(transaction);
        this.em.getTransaction().commit();
    }

    @Override
    public void update(Transaction transaction) {
        this.em.getTransaction().begin();
        this.em.merge(transaction);
        this.em.getTransaction().commit();
    }

    @Override
    public void delete(Transaction transaction) {
        this.em.getTransaction().begin();
        this.em.remove(em.contains(transaction) ? transaction : em.merge(transaction));
        this.em.getTransaction().commit();
    }

    @Override
    public Transaction getById(int id) {
        return em.find(Transaction.class, id);
    }

    @Override
    public List<Transaction> getTransactionsByCompte(int compteId) {
        return em.createQuery("from Transaction t where t.compteSource.id = :compteId or t.compteDestination.id = :compteId", Transaction.class)
                .setParameter("compteId", compteId)
                .getResultList();
    }

    @Override
    public List<Transaction> getTransactionsByDateRange(LocalDateTime start, LocalDateTime end) {
        return em.createQuery("from Transaction t where t.date between :start and :end", Transaction.class)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }
}
