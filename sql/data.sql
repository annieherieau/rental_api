USE `chatop_db`;

-- Supprimer les lignes en respectant l'ordre des clés étrangères.
START TRANSACTION;
DELETE FROM `MESSAGES`;
DELETE FROM `RENTALS`;
DELETE FROM `USERS`;
COMMIT;

-- Réinitialiser les compteurs
ALTER TABLE `USERS` AUTO_INCREMENT = 1;
ALTER TABLE `RENTALS` AUTO_INCREMENT = 1;
ALTER TABLE `MESSAGES` AUTO_INCREMENT = 1;

-- Remplacer cette valeur par un hash produit par l'encodeur Spring Boot
-- si les comptes doivent servir à tester la connexion.
SET @test_password_hash = 'A_REMPLACER_PAR_UN_HASH';

SET @picture_url =
    'https://blog.technavio.org/wp-content/uploads/2018/12/Online-House-Rental-Sites.jpg';
SET @description = 'Lorem ipsum dolor sit amet, consectetur adipiscing elit.';

START TRANSACTION;

INSERT INTO `USERS`
    (`id`, `email`, `name`, `password`, `created_at`, `updated_at`)
VALUES
    (1, 'test@test.com', 'Test TEST', @test_password_hash,
     '2022-02-02 00:00:00', '2022-08-02 00:00:00'),
    (2, 'owner@example.com', 'Owner Name', @test_password_hash,
     '2022-02-02 00:00:00', '2022-08-02 00:00:00');

INSERT INTO `RENTALS`
    (`id`, `name`, `surface`, `price`, `picture`, `description`,
     `owner_id`, `created_at`, `updated_at`)
VALUES
    (1, 'test house 1', 432.00, 300.00, @picture_url, @description,
     1, '2012-12-02 00:00:00', '2014-12-02 00:00:00'),
    (2, 'test house 2', 154.00, 200.00, @picture_url, @description,
     2, '2012-12-02 00:00:00', '2014-12-02 00:00:00'),
    (3, 'test house 3', 234.00, 100.00, @picture_url, @description,
     1, '2012-12-02 00:00:00', '2014-12-02 00:00:00');

INSERT INTO `MESSAGES`
    (`id`, `rental_id`, `user_id`, `message`, `created_at`, `updated_at`)
VALUES
    (1, 2, 1, 'Bonjour, ce logement est-il disponible ?',
     '2022-08-03 00:00:00', '2022-08-03 00:00:00');

COMMIT;