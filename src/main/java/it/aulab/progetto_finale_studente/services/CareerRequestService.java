package it.aulab.progetto_finale_studente.services;

import java.util.List;

import it.aulab.progetto_finale_studente.models.CareerRequest;
import it.aulab.progetto_finale_studente.models.User;

public interface CareerRequestService {

    boolean isRoleAlreadyAssigned(User user, CareerRequest careerRequest);

    void save(CareerRequest careerRequest, User user);

    void careerAccept(Long requestId);

    void rejectCareerRequest(Long requestId);

    CareerRequest find(Long id);

    CareerRequest findByUser(User user);

    CareerRequest getLatestAcceptedRequest(User user);
    List<CareerRequest> getAcceptedRequests(User user);
}

