package com.example.contacts2.repository;

import com.example.contacts2.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    boolean existsByEmail(String email);


    boolean existsByEmailAndIdNot(String email, Long id);
}
