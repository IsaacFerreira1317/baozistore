package com.baozistore.baozistore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication liga a configuração automática do Spring Boot e faz o
// Spring procurar nossas classes (controllers, repositories, entidades) dentro
// deste package e dos packages abaixo dele.
@SpringBootApplication
public class BaozistoreApplication {

    // Método main: é por aqui que o Java inicia o programa.
    public static void main(String[] args) {
        // Sobe o Spring, o Tomcat embutido e a conexão com o banco.
        SpringApplication.run(BaozistoreApplication.class, args);
    }
}
