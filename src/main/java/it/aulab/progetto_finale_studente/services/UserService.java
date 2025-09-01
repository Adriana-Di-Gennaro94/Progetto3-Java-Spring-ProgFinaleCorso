package it.aulab.progetto_finale_studente.services;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import it.aulab.progetto_finale_studente.dtos.UserDto;
import it.aulab.progetto_finale_studente.models.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface UserService {
      void saveUser(UserDto userDto, RedirectAttributes attributes, HttpServletRequest request, HttpServletResponse response);
      User findUserByEmail(String email);
      User find(Long id);
}
