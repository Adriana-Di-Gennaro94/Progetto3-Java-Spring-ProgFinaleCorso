package it.aulab.progetto_finale_studente.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import it.aulab.progetto_finale_studente.models.User;
import it.aulab.progetto_finale_studente.repositories.ArticleRepository;
import it.aulab.progetto_finale_studente.repositories.CareerRequestRepository;
import it.aulab.progetto_finale_studente.repositories.UserRepository;
import it.aulab.progetto_finale_studente.services.CustomUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class NotificationInterceptor implements HandlerInterceptor {
    
    @Autowired
    CareerRequestRepository careerRequestRepository;
    
    @Autowired
    ArticleRepository articleRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
    ModelAndView modelAndView) throws Exception {
        if (modelAndView != null && request.isUserInRole("ROLE_ADMIN")) {
            int careerCount = careerRequestRepository.findByIsCheckedNull().size();
            modelAndView.addObject("careerRequests", careerCount);
        }
        
        if (modelAndView != null && request.isUserInRole("ROLE_REVISOR")) {
            int revisedCount = articleRepository.findByIsAcceptedIsNull().size();
            modelAndView.addObject("articlesToBeRevised", revisedCount);
        }
        
        if (modelAndView != null && request.isUserInRole("ROLE_WRITER")) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = userRepository.findById(userDetails.getId()).orElseThrow(() -> new UsernameNotFoundException("User not found"));
            int unpublishedCount = articleRepository.countByUserAndIsPublishedFalse(user);
            modelAndView.addObject("articlesToBePublished", unpublishedCount);
        }
        
        
    }
}

