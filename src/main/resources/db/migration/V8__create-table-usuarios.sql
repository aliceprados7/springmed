create table usuarios(

    id bigint not null auto_increment,
    login varchar(100) not null unique,
    senha varchar(255) not null,

    primary key(id)

);

-- Usuario de teste: login admin@springmed.com / senha 123456 (senha gravada em BCrypt)
insert into usuarios (login, senha) values ('admin@springmed.com', '$2a$10$kmPD/2JvWLyPEnlWfsJXDOPsmWm637JLZsrvexIZZHUCGYl9zzdBa');
