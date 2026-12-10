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

