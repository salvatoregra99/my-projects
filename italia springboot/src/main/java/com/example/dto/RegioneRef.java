package com.example.dto;

/*
 * Riferimento a una regione dentro un altro DTO: solo cio' che serve a
 * riconoscerla. Record: immutabile, accessor e equals generati dal linguaggio.
 */
public record RegioneRef(Integer id, String nome) {
}
