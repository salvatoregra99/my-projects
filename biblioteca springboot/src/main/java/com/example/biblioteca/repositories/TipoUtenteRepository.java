package com.example.biblioteca.repositories;

import org.springframework.data.repository.CrudRepository;

import com.example.biblioteca.model.TipoUtente;

/*
 * Repository di TipoUtente. Il secondo parametro di CrudRepository e' il tipo
 * dell'id: String, perche' la chiave di TIPI_UTENTE e' CODICE_TIPO.
 *
 * CrudRepository, come tutti i repository del progetto.
 * JpaRepository aggiungerebbe soltanto metodi ereditati che qui non si usano:
 *   - findAll() che restituisce List invece di Iterable;
 *   - findAll(Pageable), findAll(Sort), da PagingAndSortingRepository;
 *   - flush(), saveAndFlush(), getReferenceById(), ...
 * I metodi propri con @Query, @EntityGraph o un parametro Pageable si
 * dichiarano anche in un CrudRepository (es. PubblicazioneRepository.cerca).
 *
 * Niente @Repository: Spring Data riconosce da se' le interfacce che
 * estendono Repository: l'annotazione non serve.
 */
public interface TipoUtenteRepository extends CrudRepository<TipoUtente, String> {

}
