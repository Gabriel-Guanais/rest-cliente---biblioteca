package br.edu.biblioteca.catalogo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microsserviço de CATÁLOGO.
 * Responsabilidade: cadastrar livros e controlar quantos exemplares estão disponíveis.
 * Porta: 8081
 */
@SpringBootApplication
public class CatalogoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogoApplication.class, args);
    }
}
