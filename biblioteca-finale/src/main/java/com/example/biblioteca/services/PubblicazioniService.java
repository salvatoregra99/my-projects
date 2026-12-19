package com.example.biblioteca.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.biblioteca.dto.EsemplareDto;
import com.example.biblioteca.dto.PaginaDto;
import com.example.biblioteca.dto.PubblicazioneDto;
import com.example.biblioteca.dto.PubblicazioneSinteticaDto;
import com.example.biblioteca.exceptions.NonTrovatoException;
import com.example.biblioteca.model.Esemplare;
import com.example.biblioteca.model.Pubblicazione;
import com.example.biblioteca.repositories.PubblicazioneRepository;

/*
 * Catalogo: ricerca e dettaglio delle pubblicazioni.
 * CONTRATTO-API.md par. 3.1 e 3.2.
 */
@Service
public class PubblicazioniService {

    private final PubblicazioneRepository repo;
    // serve per sapere se ogni esemplare e' disponibile
    private final EsemplariService esemplariService;

    public PubblicazioniService(PubblicazioneRepository repo, EsemplariService esemplariService) {
        this.repo = repo;
        this.esemplariService = esemplariService;
    }

    /*
     * Ricerca paginata, in ordine di titolo. I filtri sono facoltativi:
     * un filtro vuoto (es. "titolo=" dal form del client) vale come assente.
     * page e size fuori intervallo si correggono in Paginazione.richiesta.
     */
    @Transactional(readOnly = true)
    public PaginaDto<PubblicazioneSinteticaDto> cerca(String titolo, String editore, Short anno,
            String lingua, int page, int size) {

        Pageable pagina = Paginazione.richiesta(page, size, Sort.by("titolo"));
        Page<Pubblicazione> trovate = repo.cerca(vuotoANull(titolo), vuotoANull(editore), anno,
                vuotoANull(lingua), pagina);

        // Page.map converte ogni entity in DTO e conserva i dati della pagina
        Page<PubblicazioneSinteticaDto> dto = trovate.map(p -> new PubblicazioneSinteticaDto(
                p.getIdPubblicazione(),
                p.getTitolo(),
                p.getEditore().getNome(),
                p.getAnnoPubblicazione(),
                p.getLingua()));
        return PaginaDto.da(dto);
    }

    /*
     * Dettaglio con opera, editore e tutti gli esemplari.
     * findConDettaglioById carica tutto con una sola query (@EntityGraph).
     */
    @Transactional(readOnly = true)
    public PubblicazioneDto dettaglio(Integer id) {
        Pubblicazione p = repo.findConDettaglioByIdPubblicazione(id)
                .orElseThrow(() -> new NonTrovatoException("Pubblicazione " + id + " non trovata"));

        List<EsemplareDto> esemplari = new ArrayList<>();
        for (Esemplare e : p.getEsemplari()) {
            esemplari.add(esemplariService.toDto(e));
        }

        return new PubblicazioneDto(
                p.getIdPubblicazione(),
                p.getTitolo(),
                p.getIsbn(),
                p.getAnnoPubblicazione(),
                p.getLingua(),
                p.getPagine(),
                p.getOpera().getTitoloUniforme(),
                p.getEditore().getNome(),
                esemplari);
    }

    // stringa null o fatta di soli spazi -> null (filtro non applicato)
    private String vuotoANull(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        return s.trim();
    }
}
