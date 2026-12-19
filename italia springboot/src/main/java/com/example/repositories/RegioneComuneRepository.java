package com.example.repositories;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.example.model.Comune;
import com.example.model.Regione;

public interface RegioneComuneRepository extends CrudRepository<Comune, Integer> {
      List<Comune> findByIdRegioneOrderByNome(Integer idRegione);

}
