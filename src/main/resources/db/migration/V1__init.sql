create table doctors (
    id   bigserial primary key,
    name text not null
);

create table appointments (
    id               bigserial primary key,
    doctor_id        bigint not null,
    appointment_date date   not null,
    appointment_time time   not null,
    patient_email    text   not null,
    status           text   not null,

    constraint appointments_doctor_fk
        foreign key (doctor_id) references doctors (id),

    constraint appointments_status_check
        check (status in ('ACTIVE', 'CANCELLED'))
);

create unique index uq_active_appointment
    on appointments (doctor_id, appointment_date, appointment_time)
    where status = 'ACTIVE';

insert into doctors (name) values
    ('Иванов И.И.'),
    ('Петрова А.С.'),
    ('Сидоров П.Н.');
