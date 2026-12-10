CREATE DATABASE IF NOT EXISTS `chatop_db`
    DEFAULT CHARACTER SET utf8mb4;

USE `chatop_db`;

CREATE TABLE `USERS` (
    `id` INTEGER PRIMARY KEY AUTO_INCREMENT,
    `email` VARCHAR(255) NOT NULL UNIQUE,
    `name` VARCHAR(255) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `created_at` TIMESTAMP,
    `updated_at` TIMESTAMP
);

CREATE TABLE `RENTALS` (
    `id` INTEGER PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(255) NOT NULL,
    `surface` NUMERIC(10,2) NOT NULL,
    `price` NUMERIC(10,2) NOT NULL,
    `picture` VARCHAR(255),
    `description` VARCHAR(2000) NOT NULL,
    `owner_id` INTEGER NOT NULL,
    `created_at` TIMESTAMP,
    `updated_at` TIMESTAMP
);

CREATE TABLE `MESSAGES` (
    `id` INTEGER PRIMARY KEY AUTO_INCREMENT,
    `rental_id` INTEGER NOT NULL,
    `user_id` INTEGER NOT NULL,
    `message` VARCHAR(2000) NOT NULL,
    `created_at` TIMESTAMP,
    `updated_at` TIMESTAMP
);

CREATE UNIQUE INDEX `USERS_index` ON `USERS` (`email`);

ALTER TABLE `RENTALS`
    ADD FOREIGN KEY (`owner_id`) REFERENCES `USERS` (`id`);

ALTER TABLE `MESSAGES`
    ADD FOREIGN KEY (`user_id`) REFERENCES `USERS` (`id`);

ALTER TABLE `MESSAGES`
    ADD FOREIGN KEY (`rental_id`) REFERENCES `RENTALS` (`id`);
