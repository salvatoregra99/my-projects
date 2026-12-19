package com.example.dto;

import java.util.List;

/*
 * Una regione come risorsa a se', restituita da /api/regioni e
 * /api/regioni/{id}: id e nome (come RegioneRef) piu' l'elenco delle
 * province che le appartengono, in ordine di nome.
 *
 * Differenza con RegioneRef: RegioneRef resta il riferimento breve usato
 * dentro altri DTO (ProvinciaDto, ComuneDto); RegioneDto e' il dettaglio.
 * Le province sono ProvinciaRef (id, nome, sigla) e non ProvinciaDto:
 * ProvinciaDto riporterebbe la regione dentro ogni provincia, cioe' la
 * stessa informazione ripetuta.
 * 
 * 
 * 
 * 
 * - creare regioniDTO che contenga quello che contiene adesso il RegioniRef (id+nome)
 *  aggiungendo la lista delle province appartenenti alla regione regione
 
 
- modificare /api/regioni e /api/regioni/id in modo che ritornino RegioniDto e non più RegioniRef

 


 */

public record RegioneDto(
                Integer id,
                String nome,
                List<ProvinciaRef> province) {
}
