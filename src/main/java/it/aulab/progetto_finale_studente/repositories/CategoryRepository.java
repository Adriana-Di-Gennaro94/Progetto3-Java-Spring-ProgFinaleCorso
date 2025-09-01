package it.aulab.progetto_finale_studente.repositories;

import org.springframework.data.repository.ListCrudRepository;

import it.aulab.progetto_finale_studente.models.Category;

public interface CategoryRepository extends ListCrudRepository<Category, Long> {

}

