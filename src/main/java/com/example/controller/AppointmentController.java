package com.example.controller;

import com.example.entity.Appointment;
import com.example.entity.User;
import com.example.repository.AppointmentRepository;
import com.example.repository.PrescriptionRepository;
import com.example.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/patient")
public class AppointmentController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    // Save appointment
    @PostMapping("/book")
    public String saveAppointment(@RequestParam Long doctorId,
                                  @RequestParam LocalDate date,
                                  @RequestParam LocalTime time,
                                  HttpSession session) {

        String patientEmail = (String) session.getAttribute("loggedInUser");

        if (patientEmail == null) {
            return "redirect:/login";
        }

        User patient = userRepository.findByEmail(patientEmail);
        User doctor = userRepository.findById(doctorId).orElseThrow();

        Appointment appointment = new Appointment();
        appointment.setDoctorEmail(doctor.getEmail()); // fetch from DB
        appointment.setDoctorName(doctor.getName());
        appointment.setPatientEmail(patientEmail);
        appointment.setPatientName(patient.getName());
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(time);
        appointment.setStatus("BOOKED");

        appointmentRepository.save(appointment);

        return "appointment-success";
    }

    // Patient appointments
    @GetMapping("/appointments")
    public String myAppointments(HttpSession session, Model model) {

        String email = (String) session.getAttribute("loggedInUser");

        if (email == null) {
            return "redirect:/login";
        }

        model.addAttribute("appointments",
                appointmentRepository.findByPatientEmail(email));

        return "patient-appointments";
    }


    // Show doctors
    @GetMapping("/doctors")
    public String showDoctors(Model model) {

        List<User> doctors = userRepository.findByRole("DOCTOR");
        model.addAttribute("doctors", doctors);

        return "patient-doctors";
    }

    // Book appointment page
    @GetMapping("/book/{id}")
    public String bookPage(@PathVariable Long id, Model model) {

        User doctor = userRepository.findById(id).orElseThrow();
        model.addAttribute("doctor", doctor);

        return "book-appointment";
    }


}
