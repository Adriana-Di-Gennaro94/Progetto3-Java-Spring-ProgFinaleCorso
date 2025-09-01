package it.aulab.progetto_finale_studente.config;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;

import it.aulab.progetto_finale_studente.models.User;
import it.aulab.progetto_finale_studente.services.CareerRequestService;
import jakarta.servlet.http.HttpSession;
import it.aulab.progetto_finale_studente.repositories.UserRepository;
import it.aulab.progetto_finale_studente.models.CareerRequest;

@ControllerAdvice
public class GlobalModelAttributes {
      
      @Autowired
      private CareerRequestService careerRequestService;
      
      @Autowired
      private UserRepository userRepository;
      
      @ModelAttribute("careerRequest")
      public void addCareerRequestToModel(Model model, HttpSession session, Principal principal) {
            if (principal != null) {
                  User user = userRepository.findByEmail(principal.getName());
                  CareerRequest careerRequest = careerRequestService.findByUser(user);
                  model.addAttribute("careerRequest", careerRequest);
                  session.setAttribute("careerRequest", careerRequest);
            }
      }
}
