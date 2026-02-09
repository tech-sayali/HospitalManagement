package com.example.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Data
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patientEmail;
    private String patientName;

    private String doctorEmail;
    private String doctorName;

    private LocalDate appointmentDate;
    private LocalTime appointmentTime;

    private String status; // BOOKED / CANCELLED / COMPLETED

    //@Column(nullable = false)
    private Boolean prescriptionAdded = false;
}
