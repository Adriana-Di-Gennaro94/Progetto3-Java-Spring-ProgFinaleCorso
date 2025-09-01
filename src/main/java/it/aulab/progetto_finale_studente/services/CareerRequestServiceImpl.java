package it.aulab.progetto_finale_studente.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.aulab.progetto_finale_studente.models.CareerRequest;
import it.aulab.progetto_finale_studente.models.Role;
import it.aulab.progetto_finale_studente.models.User;
import it.aulab.progetto_finale_studente.repositories.CareerRequestRepository;
import it.aulab.progetto_finale_studente.repositories.RoleRepository;
import it.aulab.progetto_finale_studente.repositories.UserRepository;

// import java.util.Comparator;
import java.util.List;

@Service
public class CareerRequestServiceImpl implements CareerRequestService {
      
      @Autowired
      private CareerRequestRepository careerRequestRepository;
      
      @Autowired
      private EmailServiceImpl emailService;
      
      @Autowired
      private UserRepository userRepository;
      
      @Autowired
      private RoleRepository roleRepository;
      
      @Transactional
      public boolean isRoleAlreadyAssigned(User user, CareerRequest careerRequest) {
            List<Long> allUserIds = careerRequestRepository.findAllUserIds();
            if (!allUserIds.contains(user.getId())) {
                  return false;
            }
            
            List<Long> requests = careerRequestRepository.findByUserId(user.getId());
            return requests.stream().anyMatch(roleId -> roleId.equals(careerRequest.getRole().getId()));
      }
      
      public void save(CareerRequest careerRequest, User user) {
            careerRequest.setUser(user);
            careerRequest.setIsChecked(null);
            careerRequestRepository.save(careerRequest);
                        
            
            // Invio mail di richiesta del ruolo all'admin
            emailService.sendSimpleEmail(
            "adminlaubpost@admin.com",
            "Richiesta per ruolo: " + careerRequest.getRole().getName(),
            "C'è una nuova richiesta di collaborazione da parte di " + user.getUsername());
      }
      
      @Override
      public void careerAccept(Long requestId) {
            // Recupero la richiesta
            CareerRequest request = careerRequestRepository.findById(requestId).get();
            
            // Dalla richiesta estraggo l'utente richiedente ed il ruolo richiesto
            User user = request.getUser();
            Role role = request.getRole();
            
            // Recupero tutti i ruoli che l'utente già possiede ed aggiungo quello nuovo
            List<Role> rolesUser = user.getRoles();
            Role newRole = roleRepository.findByName(role.getName());
            rolesUser.add(newRole);
            
            // Salvo tutte le nuove modifiche
            user.setRoles(rolesUser);
            userRepository.save(user);
            request.setIsChecked(true);
            careerRequestRepository.save(request);
            
            // Invio email di conferma all'utente
            emailService.sendSimpleEmail(
            user.getEmail(),
            "Ruolo abilitato",
            "Ciao, la tua richiesta di collaborazione è stata accettata dalla nostra amministrazione");
      }
      
      @Override
      public void rejectCareerRequest(Long requestId) {
            // Recupero la richiesta
            CareerRequest request = careerRequestRepository.findById(requestId).get();
            
            // Dalla richiesta estraggo l'utente richiedente
            User user = request.getUser();
            
            // Elimino la richiesta dal repository
            // careerRequestRepository.delete(request);
            // Cambio lo stato della richiesta
            // request.setIsChecked(false);
            // CONTROLLO GLI STATI DELLA RICHIESTA 
            // Controllo lo stato attuale
            if (Boolean.TRUE.equals(request.getIsChecked())) {
                  // La richiesta era già approvata → non sovrascrivo
                  request.setIsChecked(true);
            } else {
                  // La richiesta non era approvata → la rifiuto
                  request.setIsChecked(false);
            }

            // Salvo tutte le nuove modifiche
            careerRequestRepository.save(request);
            
            // Invio email di notifica all'utente
            emailService.sendSimpleEmail(
            user.getEmail(),
            "Richiesta rifiutata",
            "Ciao, la tua richiesta di collaborazione è stata rifiutata dalla nostra amministrazione");
      }
      
      @Override
      public CareerRequest find(Long id) {
            return careerRequestRepository.findById(id).get();
      }
      
      @Override
      public CareerRequest findByUser(User user) {
            List<CareerRequest> requests = careerRequestRepository.findByUser(user);
            
            if (requests.isEmpty()) {
                  Role defaultRole = roleRepository.findByName("ROLE_USER");
                  
                  CareerRequest emptyRequest = new CareerRequest();
                  emptyRequest.setUser(user);
                  emptyRequest.setRole(defaultRole);
                  return emptyRequest;
                  
            }
            
            // Prendi l'ultima (la più recente)
            return requests.get(requests.size() - 1);
      }
      
      @Override
      public CareerRequest getLatestAcceptedRequest(User user) {
            return careerRequestRepository.findTopByUserAndIsCheckedTrueOrderByCreatedAtDesc(user);
      }
      
      @Override
      public List<CareerRequest> getAcceptedRequests(User user) {
            return careerRequestRepository.findByUserAndIsCheckedTrue(user);
      }
}
