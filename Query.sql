drop database if exists gymdb;
create database gymdb;
use gymdb;

create table instructor
(
    id    int auto_increment primary key,
    name  varchar(100) not null,
    phone varchar(20)
);

create table workout_class
(
    id            int auto_increment primary key,
    name          varchar(100) not null,
    weekday       varchar(20)  not null,
    start_time    time         not null,
    max_spots     int          not null,
    instructor_id int          not null,
    constraint chk_weekday check (weekday in ('Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday')),
    constraint chk_max_spots check (max_spots > 0),
    constraint fk_workout_instructor
        foreign key (instructor_id) references instructor (id)
            on delete restrict
);

insert into instructor (name, phone)
values ('Nicholas McFarlane', '0701111111'),
       ('Johan Glans', '0702222222'),
       ('Captain Blackbeard', '0703333333');

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Crossfit', 'Monday', '07:30', 20, 1),
       ('Spin', 'Monday', '8:00', 15, 2),
       ('Powerlifting', 'Tuesday', '9:00', 10, 1),
       ('Yoga', 'Wednesday', '17:00', 20, 2);

select id, name, weekday, start_time, max_spots
from workout_class
where weekday = 'Monday'
order by start_time asc;

select wc.name as class_name,
       wc.weekday,
       wc.start_time,
       i.name  as instructor_name
from workout_class wc
         inner join instructor i on wc.instructor_id = i.id
order by wc.weekday, wc.start_time

select i.id,
       i.name       as instructor_name,
       count(wc.id) as class_count
from instructor i
         left join workout_class wc on i.id = wc.instructor_id
group by i.id, i.name

select i.id, i.name
from instructor i
         left join workout_class wc on i.id = wc.instructor_id
where wc.id is null;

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