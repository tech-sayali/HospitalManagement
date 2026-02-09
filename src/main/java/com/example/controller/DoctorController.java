package com.example.controller;

import com.example.entity.Appointment;
import com.example.entity.Prescription;
import com.example.entity.User;
import com.example.repository.AppointmentRepository;
import com.example.repository.PrescriptionRepository;
import com.example.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class DoctorController {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @GetMapping("/doctor/dashboard")
    public String dashboard(HttpSession session) {

        String email = (String) session.getAttribute("loggedInUser");
        String role  = (String) session.getAttribute("loggedInRole");

        if (email == null || !"DOCTOR".equals(role)) {
            return "redirect:/login";
        }

        return "doctor-dashboard";
    }

    @GetMapping("/prescription/add/{patientEmail}/{appointmentId}")
    public String addPrescriptionPage(@PathVariable String patientEmail,
                                      @PathVariable Long appointmentId,
                                      HttpSession session,
                                      Model model) {

        String doctorEmail = (String) session.getAttribute("loggedInUser");
        String role = (String) session.getAttribute("loggedInRole");

        if (doctorEmail == null || !"DOCTOR".equals(role)) {
            return "redirect:/login";
        }

        User doctor = userRepository.findByEmail(doctorEmail);
        User patient = userRepository.findByEmail(patientEmail);

        model.addAttribute("doctor", doctor);
        model.addAttribute("patient", patient);
        model.addAttribute("appointmentId", appointmentId);

        return "doctor-add-prescription";
    }



    @PostMapping("/doctor/prescription/save")
    public String savePrescription(@RequestParam String patientEmail,
                                   @RequestParam String doctorName,
                                   @RequestParam String medicines,
                                   @RequestParam String notes,
                                   @RequestParam String status,
                                   @RequestParam LocalDate date,
                                   @RequestParam Long appointmentId,
                                   HttpSession session) {

        String doctorEmail = (String) session.getAttribute("loggedInUser");
        String role = (String) session.getAttribute("loggedInRole");

        if (doctorEmail == null || !"DOCTOR".equals(role)) {
            return "redirect:/login";
        }

        Prescription p = new Prescription();
        p.setPatientEmail(patientEmail);
        p.setDoctorEmail(doctorEmail);
        p.setDoctorName(doctorName);
        p.setMedicines(medicines);
        p.setNotes(notes);
        p.setStatus(status);
        p.setDate(date);

        prescriptionRepository.save(p);

        Appointment appointment =
                appointmentRepository.findById(appointmentId).orElseThrow();

        appointment.setPrescriptionAdded(true);
        appointment.setStatus("COMPLETED");

        appointmentRepository.save(appointment);

        return "redirect:/doctor/dashboard";
    }



    @GetMapping("/doctor/appointments")
    public String doctorAppointments(HttpSession session, Model model) {

        String doctorEmail = (String) session.getAttribute("loggedInUser");
        String role = (String) session.getAttribute("loggedInRole");

        if (doctorEmail == null || !"DOCTOR".equals(role)) {
            return "redirect:/login";
        }

        model.addAttribute("appointments",
                appointmentRepository.findByDoctorEmail(doctorEmail));

        return "doctor-appointments";
    }


    @GetMapping("/doctor/my-patients")
    public String myPatients(HttpSession session, Model model) {

        String doctorEmail = (String) session.getAttribute("loggedInUser");
        String role = (String) session.getAttribute("loggedInRole");

        if (doctorEmail == null || !"DOCTOR".equals(role)) {
            return "redirect:/login";
        }

        // Fetch appointments of logged-in doctor
        List<Appointment> appointments =
                appointmentRepository.findByDoctorEmail(doctorEmail);

        // Remove duplicate patients (same patient may have multiple appointments)
        Map<String, Appointment> uniquePatients = new LinkedHashMap<>();
        for (Appointment a : appointments) {
            uniquePatients.putIfAbsent(a.getPatientEmail(), a);
        }

        model.addAttribute("patients", uniquePatients.values());

        return "doctor-my-patients";
    }



}

