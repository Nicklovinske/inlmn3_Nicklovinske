# ***--1***

drop database if exists gymdb;
create database gymdb;
use gymdb;

create table instructor (id int auto_increment primary key,
name varchar(100) not null,
phone varchar(20)
);

create table workout_class (id int auto_increment primary key,
name varchar(100) not null,
weekday varchar(20)  not null,
start_time time not null,
max_spots int not null,
instructor_id int not null,
constraint chk_weekday check(weekday in('Monday','Tuesday','Wednesday','Thursday','Friday')),
constraint chk_max_spots check (max_spots > 0),
constraint fk_workout_instructor
foreign key (instructor_id) references instructor (id)
on delete restrict
);

# ***--2***

insert into instructor (name, phone)
values ('Nicholas McFarlane', '0701111111'), ('Johan Glans', '0702222222'), ('Captain Blackbeard', '0703333333');

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Crossfit', 'Monday', '07:30', 20, 1), ('Spin', 'Monday', '8:00', 15, 2), ('Powerlifting', 'Tuesday', '9:00',
10, 1), ('Yoga', 'Wednesday', '17:00', 20, 2);

# ***--3***

*select id, name, weekday, start_time, max_spots
from workout_class
where weekday = 'Monday'
order by start_time asc;*

**svar:**
1,Crossfit,Monday,07:30:00,20
2,Spin,Monday,08:00:00,15

*select wc.name as class_name,
wc.weekday,
wc.start_time,
i.name as instructor_name
from workout_class wc
inner join instructor i on wc.instructor_id = i.id
order by wc.weekday, wc.start_time*

**svar:**
Crossfit,Monday,07:30:00,Nicholas McFarlane
Spin,Monday,08:00:00,Johan Glans
Powerlifting,Tuesday,09:00:00,Nicholas McFarlane
Yoga,Wednesday,17:00:00,Johan Glans

*select i.id,
i.name as instructor_name,
count(wc.id) as class_count
from instructor i
left join workout_class wc on i.id = wc.instructor_id
group by i.id, i.name*

**svar:**
1,Nicholas McFarlane,2
2,Johan Glans,2
3,Captain Blackbeard,0

*select i.id, i.name
from instructor i
left join workout_class wc on i.id = wc.instructor_id
where wc.id is null;*

**svar:**
3,Captain Blackbeard

# ***--4***

***Instructor Class***

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 20)
    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    protected Instructor(){}

    public Instructor(String name, String phone){
        this.name = name;
        this.phone = phone;
    }

    public Integer getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public String getPhone(){
        return phone;
    }

    public void setPhone(String phone){
        this.phone = phone;
    }

    public List<WorkoutClass> getWorkoutClasses(){
        return workoutClasses;
    }

    @Override
    public String toString(){
        return "Instructor [id=" + id + ", name=" + name + ", phone=" + phone + "]";
    }

***WorkoutClass Class***

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 20)
    private String weekday;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "max_spots", nullable = false)
    private int maxSpots;

    @ManyToOne(optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    protected WorkoutClass() {
    }

    public WorkoutClass(String name, String weekday, LocalTime startTime, int maxSpots, Instructor instructor) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    @Override
    public String toString() {
        String instructorName = (instructor != null) ? instructor.getName() : "None";
        return "WorkoutClass{id=" + id +
                ", name='" + name + '\'' +
                ", weekday='" + weekday + '\'' +
                ", startTime=" + startTime +
                ", maxSpots=" + maxSpots +
                ", instructor='" + instructorName + "'}";
    }

# ***--5***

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
            return em.createQuery("select w from WorkoutClass w", WorkoutClass.class).getResultList();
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

# ***--6***

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entities.Instructor;
import org.example.entities.WorkoutClass;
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
        }
    }

}

# ***--8***

create table member
(
id    int auto_increment primary key,
name  varchar(100) not null,
email varchar(150) not null unique
);

create table booking
(
member_id        int not null,
workout_class_id int not null,
primary key (member_id, workout_class_id),
constraint fk_booking_member
foreign key (member_id) references member (id)
on delete cascade,
constraint fk_booking_workout_class
foreign key (workout_class_id) references workout_class (id)
on delete cascade
);

insert into member(name, email)
values ('Darth Vader', 'gloryoftheempire@gmail.com'),
('Darth Revan', 'kotor@yahoo.com'),
('Link', 'boywithoutafairy@hotmail.com');

insert into booking (member_id, workout_class_id)
values (1, 1),
(1, 2),
(2, 1),
(2, 2),
(3, 3),
(3, 4);

SELECT wc.name            AS class_name,
wc.weekday,
COUNT(b.member_id) AS booking_count
FROM workout_class wc
LEFT JOIN booking b ON wc.id = b.workout_class_id
GROUP BY wc.id, wc.name, wc.weekday;

# ***--9***

@Entity
@Table(name = "member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;


    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @ManyToMany
    @JoinTable(
            name = "booking",
            joinColumns = @JoinColumn(name = "member_id"),
            inverseJoinColumns = @JoinColumn(name = "workout_class_id"))
    private Set<WorkoutClass> bookedClasses = new HashSet<>();

    protected Member() {
    }

    public Member(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public void bookClass(WorkoutClass workoutClass) {
        this.bookedClasses.add(workoutClass);
        workoutClass.getMembers().add(this);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<WorkoutClass> getBookedClasses() {
        return bookedClasses;
    }

    @Override
    public String toString() {
        return "Member{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", bookedClasses=" + bookedClasses +
                '}';
    }
}

***Updates to WorkoutClass.java***

@ManyToMany(mappedBy = "bookedClasses")
private Set<WorkoutClass> members = new HashSet<>();

public Set<WorkoutClass> getMembers() {
return members;
}


***public class MemberRepository*** {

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

***Updates to Main.java***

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
