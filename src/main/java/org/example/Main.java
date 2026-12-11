package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entities.Instructor;
import org.example.entities.WorkoutClass;
import org.example.respository.MemberRepository;
import org.example.respository.WorkoutClassRepository;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main() {
        String dbUser = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hikari.username", dbUser);
        properties.put("hibernate.hikari.password", dbPassword);

        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(
                "gymdb-pu", properties)) {
            WorkoutClassRepository repository = new WorkoutClassRepository(emf);

            IO.println("1. All Workout Classes");
            repository.findAll().forEach(IO::println);

            IO.println("2. Monday Classes");
            repository.findByWeekday("Monday").forEach(IO::println);

            Instructor instructor1;
            try (EntityManager em = emf.createEntityManager()) {
                instructor1 = em.find(Instructor.class, 1);
            }

            IO.println("3. Create New Class");
            WorkoutClass newClass = new WorkoutClass(
                    "Cardio", "Thursday", LocalTime.of(18, 0), 10, instructor1);
            WorkoutClass created = repository.create(newClass);
            IO.println("Created Class: " + created);

            IO.println("4. Find By Id (" + created.getId() + ")");
            repository.findById(created.getId()).ifPresentOrElse(
                    wc -> IO.println("Found Class: " + wc),
                    () -> IO.println("Class not found")
            );

            IO.println("5. Update Class");
            created.setMaxSpots(15);
            created.setStartTime(LocalTime.of(19, 0));
            WorkoutClass updated = repository.update(created);
            IO.println("Updated Class: " + updated);

            IO.println("6. Delete Class");
            boolean deleted = repository.delete(created.getId());
            IO.println("Deleted Class: " + deleted);

            IO.println("7. Find All Classes");
            repository.findAll().forEach(IO::println);

            MemberRepository memberRepository = new MemberRepository(emf);

            IO.println("8. All Members and Bookings");
            memberRepository.findAllWithBookings().forEach(member -> {
                IO.println(member);
                member.getBookedClasses().forEach(wc -> IO.println(wc));
            });

            IO.println("9. Book Member 1 In Class 4");
            memberRepository.bookClass(1, 4);

            IO.println("10. Member 1 Booked Classes After New Booking");
            memberRepository.findByIdWithBookings(1).ifPresent(member -> {
                IO.println(member.getName() + "'s Booked Classes: ");
                member.getBookedClasses().forEach(wc -> IO.println(wc));
            });
        }
    }
}
