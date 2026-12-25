--liquibase formatted sql
--changeset ilya:1
CREATE SCHEMA IF NOT EXISTS project;
CREATE TABLE IF NOT EXISTS project.user_table (
id BIGSERIAL PRIMARY KEY,
name VARCHAR(255),
city VARCHAR(255),
date TIMESTAMP WITH TIME ZONE
);