package com.salvatore.tracker_spese.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.salvatore.tracker_spese.entity.Categoria;
import com.salvatore.tracker_spese.exception.ConflictException;
import com.salvatore.tracker_spese.exception.NotFoundException;
import com.salvatore.tracker_spese.repository.CategoriaRepository;

/**
 * Unit test di CategoriaService.
 * 
 * Strategia:
 * - Mock del repository (non tocchiamo il database)
 * - Verifichiamo sia il risultato restituito sia le interazioni con il
 * repository
 * - Copriamo i casi felici e i casi di errore di business
 */
@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaService categoriaService;

    // ------------------------------------------------------------------
    // trovaTutte
    // ------------------------------------------------------------------

    @Test
    void trovaTutte_restituisceListaDalRepository() {
        // given
        Categoria cat1 = creaCategoriaConId(1L, "Affitto");
        Categoria cat2 = creaCategoriaConId(2L, "Cibo");
        when(categoriaRepository.findAll()).thenReturn(List.of(cat1, cat2));

        // when
        List<Categoria> risultato = categoriaService.trovaTutte();

        // then
        assertThat(risultato).containsExactly(cat1, cat2);
        verify(categoriaRepository).findAll();
    }

    // ------------------------------------------------------------------
    // trovaPerId
    // ------------------------------------------------------------------

    @Test
    void trovaPerId_quandoEsiste_restituisceCategoria() {
        // given
        Categoria categoria = creaCategoriaConId(10L, "Carburante");
        when(categoriaRepository.findById(10L)).thenReturn(Optional.of(categoria));

        // when
        Categoria risultato = categoriaService.trovaPerId(10L);

        // then
        assertThat(risultato.getId()).isEqualTo(10L);
        assertThat(risultato.getNome()).isEqualTo("Carburante");
    }

    @Test
    void trovaPerId_quandoNonEsiste_lanciaNotFoundException() {
        // given
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> categoriaService.trovaPerId(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }

    // ------------------------------------------------------------------
    // crea
    // ------------------------------------------------------------------

    @Test
    void crea_quandoNomeLibero_salvaERestituisceCategoria() {
        // given
        when(categoriaRepository.existsByNome("Viaggi")).thenReturn(false);

        // simuliamo il comportamento di JPA: dopo il save l'entity ha l'id
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(invocation -> {
            Categoria daSalvare = invocation.getArgument(0);
            return creaCategoriaConId(5L, daSalvare.getNome());
        });

        // when
        Categoria creata = categoriaService.crea("Viaggi");

        // then
        assertThat(creata.getId()).isEqualTo(5L);
        assertThat(creata.getNome()).isEqualTo("Viaggi");

        // verifichiamo che sia stato passato un oggetto con il nome corretto
        ArgumentCaptor<Categoria> captor = ArgumentCaptor.forClass(Categoria.class);
        verify(categoriaRepository).save(captor.capture());
        assertThat(captor.getValue().getNome()).isEqualTo("Viaggi");
    }

    @Test
    void crea_quandoNomeGiaEsiste_lanciaConflictException() {
        // given
        when(categoriaRepository.existsByNome("Affitto")).thenReturn(true);

        // when / then
        assertThatThrownBy(() -> categoriaService.crea("Affitto"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Affitto");

        // importante: non deve chiamare save
        verify(categoriaRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // aggiorna
    // ------------------------------------------------------------------

    @Test
    void aggiorna_quandoNomeLibero_aggiornaERestituisce() {
        // given
        Categoria esistente = creaCategoriaConId(3L, "VecchioNome");
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(esistente));
        when(categoriaRepository.findByNome("NuovoNome")).thenReturn(Optional.empty());
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        Categoria aggiornata = categoriaService.aggiorna(3L, "NuovoNome");

        // then
        assertThat(aggiornata.getNome()).isEqualTo("NuovoNome");
        verify(categoriaRepository).save(esistente);
    }

    @Test
    void aggiorna_quandoStessoNome_nonLanciaConflitto() {
        // given – l'utente rinvia lo stesso nome che ha già
        Categoria esistente = creaCategoriaConId(3L, "Affitto");
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(esistente));
        when(categoriaRepository.findByNome("Affitto")).thenReturn(Optional.of(esistente));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        Categoria aggiornata = categoriaService.aggiorna(3L, "Affitto");

        // then – non deve lanciare eccezione
        assertThat(aggiornata.getNome()).isEqualTo("Affitto");
    }

    @Test
    void aggiorna_quandoNomeAppartieneAdAltraCategoria_lanciaConflictException() {
        // given
        Categoria daAggiornare = creaCategoriaConId(3L, "Vecchio");
        Categoria altra = creaCategoriaConId(7L, "NuovoNome");

        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(daAggiornare));
        when(categoriaRepository.findByNome("NuovoNome")).thenReturn(Optional.of(altra));

        // when / then
        assertThatThrownBy(() -> categoriaService.aggiorna(3L, "NuovoNome"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("NuovoNome");

        verify(categoriaRepository, never()).save(any());
    }

    @Test
    void aggiorna_quandoIdNonEsiste_lanciaNotFoundException() {
        // given
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> categoriaService.aggiorna(99L, "Qualsiasi"))
                .isInstanceOf(NotFoundException.class);
    }

    // ------------------------------------------------------------------
    // elimina
    // ------------------------------------------------------------------

    @Test
    void elimina_quandoEsiste_cancellaLaCategoria() {
        // given
        Categoria daEliminare = creaCategoriaConId(4L, "DaCancellare");
        when(categoriaRepository.findById(4L)).thenReturn(Optional.of(daEliminare));

        // when
        categoriaService.elimina(4L);

        // then
        verify(categoriaRepository).delete(daEliminare);
    }

    @Test
    void elimina_quandoIdNonEsiste_lanciaNotFoundException() {
        // given
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> categoriaService.elimina(99L))
                .isInstanceOf(NotFoundException.class);

        verify(categoriaRepository, never()).delete(any());
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    /**
     * Crea una Categoria con id già valorizzato.
     * Serve perché il costruttore pubblico non accetta l'id
     * (viene assegnato dal database).
     */
    private Categoria creaCategoriaConId(Long id, String nome) {
        Categoria categoria = new Categoria(nome);
        // Usiamo reflection solo in test per impostare l'id privato.
        // Alternativa più pulita: aggiungere un package-private setter o un costruttore
        // di test.
        try {
            var field = Categoria.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(categoria, id);
        } catch (Exception e) {
            throw new RuntimeException("Impossibile impostare l'id in test", e);
        }
        return categoria;
    }
}