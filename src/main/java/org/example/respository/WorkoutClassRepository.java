package org.example.respository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.example.entities.WorkoutClass;

import java.util.List;
import java.util.Optional;

public class WorkoutClassRepository {

    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public WorkoutClass create(WorkoutClass workoutClass) {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            em.persist(workoutClass);
            tx.commit();
            return workoutClass;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    public Optional<WorkoutClass> findById(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return Optional.ofNullable(em.find(WorkoutClass.class, id));
        }
    }

    public List<WorkoutClass> findAll() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("select w from WorkoutClass w join fetch w.instructor", WorkoutClass.class).getResultList();
        }
    }

    public WorkoutClass update(WorkoutClass workoutClass) {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            WorkoutClass merged = em.merge(workoutClass);
            tx.commit();
            return merged;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    public boolean delete(Integer id) {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();
            WorkoutClass existing = em.find(WorkoutClass.class, id);
            if (existing == null) {
                tx.rollback();
                return false;
            }
            em.remove(existing);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }

    public List<WorkoutClass> findByWeekday(String weekday) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "select wc from WorkoutClass wc join fetch wc.instructor" +
                                    " where wc.weekday = :weekday order by wc.startTime", WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        }
    }
}
