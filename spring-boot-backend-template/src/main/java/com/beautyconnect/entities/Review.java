package com.beautyconnect.entities;


import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
//@NoArgsConstructor: required by JPA/Hibernate reflection to instantiate entities (and restores default ctor removed by @AllArgsConstructor).
@AllArgsConstructor
//@AllArgsConstructor: optional convenience for tests/builders; avoid in prod code since id & createdAt are DB/Hibernate-managed.
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
 // Override JPA's default EAGER fetch to avoid unnecessary joins and N+1 queries
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String comment;
//By default, JPA maps a Java String to VARCHAR(255), which limits a user's review comment to 255 characters. If someone writes a longer review, the database will throw an error (like Data too long for column 'comment').
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}