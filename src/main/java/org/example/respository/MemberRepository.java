package org.example.respository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.example.entities.Member;
import org.example.entities.WorkoutClass;

import java.util.List;
import java.util.Optional;

public class MemberRepository {

    private final EntityManagerFactory emf;

    public MemberRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public List<Member> findAllWithBookings() {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                    "select distinct m from Member m " +
                            "left join fetch m.bookedClasses wc " +
                            "left join fetch wc.instructor " +
                            "order by m.id",
                    Member.class
            ).getResultList();
        }
    }

    public Optional<Member> findByIdWithBookings(Integer memberId) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "select m from Member m " +
                                    "left join fetch m.bookedClasses wc " +
                                    "left join fetch wc.instructor " +
                                    "where m.id = :memberId",
                            Member.class
                    ).setParameter("memberId", memberId)
                    .getResultStream()
                    .findFirst();
        }
    }

    public void bookClass(Integer memberId, Integer workoutClassId) {
        EntityTransaction tx = null;
        try (EntityManager em = emf.createEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Member member = em.find(Member.class, memberId);
            WorkoutClass workoutClass = em.find(WorkoutClass.class, workoutClassId);

            if (member == null || workoutClass == null) {
                throw new IllegalArgumentException("Member or WorkoutClass not found");
            }

            member.bookClass(workoutClass);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
    }
}
