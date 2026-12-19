package com.example.dto;

/*
 * Riferimento a una provincia dentro un altro DTO: id, nome e sigla.
 */
public record ProvinciaRef(Integer id, String nome, String sigla) {
}
