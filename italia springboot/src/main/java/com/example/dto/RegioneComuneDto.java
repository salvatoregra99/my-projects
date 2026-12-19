package com.example.dto;

import java.util.List;

/*- creare regioniDTO che contenga qunato segue
 
- creare un dto (a), creare una nuova url (e), metodo controller (d), service (c), repository (b) + test (repo+service)
 
NON RIUTILIZZARE ALCUN METODO GIA’ ESISTENTE */

public record RegioneComuneDto( 
	Integer id, 
	String nome, 
	List<ComuniRef> comuni) { }

