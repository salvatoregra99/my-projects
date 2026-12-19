package com.example.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import com.example.repositories.ComuniRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.model.Regione;
import com.example.model.Comune;
import com.example.repositories.RegioneComuneRepository;

@SpringBootTest 
public class RegioneComuneServiceTest {
    @Autowired 
    private RegioneComuneRepository repo;

    @Test
    void testFindByIdRegioneOrderByNome() {

          List<Comune> comuni = repo.findByIdRegioneOrderByNome( 2);
        assertEquals(74, comuni.size());
        assertEquals("Allein", comuni.get(0).getNome());
        assertEquals("Villeneuve", comuni.get(comuni.size() - 1).getNome());
        comuni.forEach(c -> assertEquals(2, c.getIdRegione()));
    
    }
}
