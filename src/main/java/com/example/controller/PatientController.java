package com.example.controller;

import com.example.repository.PrescriptionRepository;
import com.example.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PatientController {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/patient/dashboard")
    public String dashboard(HttpSession session) {

        String email = (String) session.getAttribute("loggedInUser");
        String role  = (String) session.getAttribute("loggedInRole");

        if (email == null || !"PATIENT".equals(role)) {
            return "redirect:/login";
        }

        return "patient-dashboard";
    }

    @GetMapping("/patient/prescriptions")
    public String myPrescriptions(HttpSession session, Model model) {

        String email = (String) session.getAttribute("loggedInUser");

        if (email == null) {
            return "redirect:/login";
        }

        model.addAttribute("prescriptions",
                prescriptionRepository.findByPatientEmail(email));

        return "patient-prescriptions";
    }
}
