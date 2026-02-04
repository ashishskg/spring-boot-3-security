create table users(username varchar(50) not null primary key,password varchar(500) not null,enabled boolean not null);
create table authorities (username varchar(50) not null,authority varchar(50) not null,constraint fk_authorities_users foreign key(username) references users(username));
create unique index ix_auth_username on authorities (username,authority);

insert into  users values ('user', '{noop}userwelove@12345', '1');
insert into authorities values('user', 'read');

insert into users values ('admin', '{bcrypt}{bcrypt}$2a$12$ymu0SGmWULXzpsAhXOQE8eTWVoudpMFQbE86O/d8rYT73Xi7rnb7y', '1');
insert into authoroities values('admin', 'admin');

==============
Creating customer table
=============

CREATE TABLE `customer` (
  `id` int NOT NULL AUTO_INCREMENT,
  `email` varchar(45) NOT NULL,
  `pwd` varchar(200) NOT NULL,
  `role` varchar(45) NOT NULL,
  PRIMARY KEY (`id`)
);

INSERT  INTO `customer` (`email`, `pwd`, `role`) VALUES ('user@test.com', '{noop}userwelove@12345', 'read');
INSERT  INTO `customer` (`email`, `pwd`, `role`) VALUES ('admin@test.com', '{bcrypt}$2a$12$ymu0SGmWULXzpsAhXOQE8eTWVoudpMFQbE86O/d8rYT73Xi7rnb7y', 'admin');