package com.annie.p3.rental_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.annie.p3.rental_api.entity.MessageEntity;

/** Dépôt JPA des messages envoyés sur les annonces */
public interface MessageRepository extends JpaRepository<MessageEntity, Integer> {

}
