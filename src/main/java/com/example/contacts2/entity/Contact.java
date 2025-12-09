package com.example.contacts2.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "contacts")
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Имя обязательно")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Телефон обязателен")
    @Pattern(
            regexp = "^[+0-9()\\n\\r\\-\\s]{5,20}$",
            message = "Неверный формат телефона"
    )
    @Column(nullable = false, length = 32)
    private String phone;

    @Email(message = "Неверный email")
    @NotBlank(message = "Email обязателен")
    @Column(nullable = false, unique = true)
    private String email;

    // --- getters/setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
