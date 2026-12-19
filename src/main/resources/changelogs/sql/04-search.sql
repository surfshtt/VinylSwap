--liquibase formatted sql

--changeset fk8ght:04 dbms:postgresql
alter table vinyls
    alter column artist type varchar(80) collate "und-x-icu",
    alter column title type varchar(100) collate "und-x-icu";
