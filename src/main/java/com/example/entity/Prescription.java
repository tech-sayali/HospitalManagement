package com.example.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patientEmail;
    private String doctorEmail;
    private String doctorName;

    @Column(length = 2000)
    private String medicines;

    @Column(length = 2000)
    private String notes;

    private String status; // ACTIVE / COMPLETED
    private LocalDate date;

    @Column(nullable = true)
    private Long appointmentId;

}

