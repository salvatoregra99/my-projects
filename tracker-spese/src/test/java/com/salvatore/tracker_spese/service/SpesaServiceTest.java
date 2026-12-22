package com.salvatore.tracker_spese.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.salvatore.tracker_spese.entity.Categoria;
import com.salvatore.tracker_spese.entity.Spesa;
import com.salvatore.tracker_spese.exception.NotFoundException;
import com.salvatore.tracker_spese.repository.CategoriaRepository;
import com.salvatore.tracker_spese.repository.SpesaRepository;

/**
 * Unit test di SpesaService.
 * Repository mockati: nessun database, test veloci e isolati.
 */
@ExtendWith(MockitoExtension.class)
class SpesaServiceTest {

    @Mock
    private SpesaRepository spesaRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private SpesaService spesaService;

    // ------------------------------------------------------------------
    // trovaTutte
    // ------------------------------------------------------------------

    @Test
    void trovaTutte_restituisceListaDalRepository() {
        // given
        Categoria cibo = creaCategoriaConId(1L, "Cibo");
        Spesa s1 = creaSpesaConId(1L, "Pane", cibo);
        Spesa s2 = creaSpesaConId(2L, "Latte", cibo);
        when(spesaRepository.findAll()).thenReturn(List.of(s1, s2));

        // when
        List<Spesa> risultato = spesaService.trovaTutte();

        // then
        assertThat(risultato).containsExactly(s1, s2);
        verify(spesaRepository).findAll();
    }

    // ------------------------------------------------------------------
    // trovaPerId
    // ------------------------------------------------------------------

    @Test
    void trovaPerId_quandoEsiste_restituisceSpesa() {
        // given
        Spesa spesa = creaSpesaConId(10L, "Pieno auto", creaCategoriaConId(2L, "Auto"));
        when(spesaRepository.findById(10L)).thenReturn(Optional.of(spesa));

        // when
        Spesa risultato = spesaService.trovaPerId(10L);

        // then
        assertThat(risultato.getId()).isEqualTo(10L);
        assertThat(risultato.getDescrizione()).isEqualTo("Pieno auto");
    }

    @Test
    void trovaPerId_quandoNonEsiste_lanciaNotFoundException() {
        // given
        when(spesaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> spesaService.trovaPerId(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");
    }

    // ------------------------------------------------------------------
    // trovaPerCategoria
    // ------------------------------------------------------------------

    @Test
    void trovaPerCategoria_quandoCategoriaEsiste_restituisceSpese() {
        // given
        Categoria cibo = creaCategoriaConId(1L, "Cibo");
        Spesa spesa = creaSpesaConId(5L, "Pizza", cibo);
        when(categoriaRepository.existsById(1L)).thenReturn(true);
        when(spesaRepository.findByCategoriaId(1L)).thenReturn(List.of(spesa));

        // when
        List<Spesa> risultato = spesaService.trovaPerCategoria(1L);

        // then
        assertThat(risultato).containsExactly(spesa);
    }

    @Test
    void trovaPerCategoria_quandoCategoriaNonEsiste_lanciaNotFoundException() {
        // given
        when(categoriaRepository.existsById(99L)).thenReturn(false);

        // when / then
        assertThatThrownBy(() -> spesaService.trovaPerCategoria(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");

        verify(spesaRepository, never()).findByCategoriaId(any());
    }

    // ------------------------------------------------------------------
    // crea
    // ------------------------------------------------------------------

    @Test
    void crea_quandoCategoriaEsiste_salvaERestituisceSpesa() {
        // given
        Categoria cibo = creaCategoriaConId(1L, "Cibo");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(cibo));
        when(spesaRepository.save(any(Spesa.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        Spesa creata = spesaService.crea("Cena", new BigDecimal("30.00"),
                LocalDate.of(2026, 12, 20), 1L);

        // then
        assertThat(creata.getDescrizione()).isEqualTo("Cena");
        assertThat(creata.getImporto()).isEqualByComparingTo("30.00");
        assertThat(creata.getData()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(creata.getCategoria()).isSameAs(cibo);

        ArgumentCaptor<Spesa> captor = ArgumentCaptor.forClass(Spesa.class);
        verify(spesaRepository).save(captor.capture());
        assertThat(captor.getValue().getCategoria().getId()).isEqualTo(1L);
    }

    @Test
    void crea_quandoCategoriaNonEsiste_lanciaNotFoundException() {
        // given
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> spesaService.crea("Cena", new BigDecimal("30.00"),
                LocalDate.of(2026, 12, 20), 99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");

        verify(spesaRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // aggiorna
    // ------------------------------------------------------------------

    @Test
    void aggiorna_quandoSpesaECategoriaEsistono_aggiornaIRestituisce() {
        // given
        Categoria vecchia = creaCategoriaConId(1L, "Cibo");
        Categoria nuova = creaCategoriaConId(2L, "Auto");
        Spesa esistente = creaSpesaConId(3L, "Vecchia descrizione", vecchia);

        when(spesaRepository.findById(3L)).thenReturn(Optional.of(esistente));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(nuova));
        when(spesaRepository.save(any(Spesa.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        Spesa aggiornata = spesaService.aggiorna(3L, "Pieno auto",
                new BigDecimal("45.50"), LocalDate.of(2026, 12, 21), 2L);

        // then
        assertThat(aggiornata.getDescrizione()).isEqualTo("Pieno auto");
        assertThat(aggiornata.getImporto()).isEqualByComparingTo("45.50");
        assertThat(aggiornata.getData()).isEqualTo(LocalDate.of(2026, 12, 21));
        assertThat(aggiornata.getCategoria().getId()).isEqualTo(2L);
        verify(spesaRepository).save(esistente);
    }

    @Test
    void aggiorna_quandoSpesaNonEsiste_lanciaNotFoundException() {
        // given
        when(spesaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> spesaService.aggiorna(99L, "Qualsiasi",
                new BigDecimal("1.00"), LocalDate.of(2026, 12, 21), 1L))
                .isInstanceOf(NotFoundException.class);

        verify(spesaRepository, never()).save(any());
    }

    @Test
    void aggiorna_quandoCategoriaNonEsiste_lanciaNotFoundException() {
        // given
        Categoria cibo = creaCategoriaConId(1L, "Cibo");
        Spesa esistente = creaSpesaConId(3L, "Pane", cibo);
        when(spesaRepository.findById(3L)).thenReturn(Optional.of(esistente));
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> spesaService.aggiorna(3L, "Pane",
                new BigDecimal("2.50"), LocalDate.of(2026, 12, 21), 99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("99");

        verify(spesaRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // elimina
    // ------------------------------------------------------------------

    @Test
    void elimina_quandoEsiste_cancellaLaSpesa() {
        // given
        Spesa daEliminare = creaSpesaConId(4L, "DaCancellare", creaCategoriaConId(1L, "Cibo"));
        when(spesaRepository.findById(4L)).thenReturn(Optional.of(daEliminare));

        // when
        spesaService.elimina(4L);

        // then
        verify(spesaRepository).delete(daEliminare);
    }

    @Test
    void elimina_quandoNonEsiste_lanciaNotFoundException() {
        // given
        when(spesaRepository.findById(99L)).thenReturn(Optional.empty());

        // when / then
        assertThatThrownBy(() -> spesaService.elimina(99L))
                .isInstanceOf(NotFoundException.class);

        verify(spesaRepository, never()).delete(any());
    }

    // ------------------------------------------------------------------
    // Helper
    // ------------------------------------------------------------------

    private Categoria creaCategoriaConId(Long id, String nome) {
        Categoria categoria = new Categoria(nome);
        impostaId(categoria, "id", id);
        return categoria;
    }

    private Spesa creaSpesaConId(Long id, String descrizione, Categoria categoria) {
        Spesa spesa = new Spesa(descrizione, new BigDecimal("10.00"), LocalDate.of(2026, 12, 1), categoria);
        impostaId(spesa, "id", id);
        return spesa;
    }

    /**
     * Imposta un campo privato (l'id) via reflection.
     * Solo per i test: nel codice vero l'id lo assegna il database.
     */
    private void impostaId(Object target, String campo, Long valore) {
        try {
            var field = target.getClass().getDeclaredField(campo);
            field.setAccessible(true);
            field.set(target, valore);
        } catch (Exception e) {
            throw new RuntimeException("Impossibile impostare " + campo + " in test", e);
        }
    }
}
