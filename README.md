# ***--1***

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
constraint chk_weekday check(weekday in('Monday','Tuesday','Wednesday','Thursday','Friday')),
constraint chk_max_spots check (max_spots > 0),
constraint fk_workout_instructor
foreign key (instructor_id) references instructor (id)
on delete restrict
);

# ***--2***

insert into instructor (name, phone)
values ('Nicholas McFarlane', '0701111111'),
('Johan Glans', '0702222222'),
('Captain Blackbeard', '0703333333');

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Crossfit', 'Monday', '07:30', 20, 1),
('Spin', 'Monday', '8:00', 15, 2),
('Powerlifting', 'Tuesday', '9:00', 10, 1),
('Yoga', 'Wednesday', '17:00', 20, 2);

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

