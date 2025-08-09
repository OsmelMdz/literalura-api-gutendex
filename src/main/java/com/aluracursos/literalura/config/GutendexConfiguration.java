package com.aluracursos.literalura.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class GutendexConfiguration {
    public String getUrlBase() {
        return "https://gutendex.com/books/";
    }
}
