package it.aulab.progetto_finale_studente.dtos;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class CategoryDto {
    private long id;
    private String name;
    private Integer numberOfArticles;
}

