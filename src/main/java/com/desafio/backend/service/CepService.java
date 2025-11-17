package com.desafio.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.desafio.backend.dto.CepResponse;

@Service
public class CepService {

    private final WebClient webClient = WebClient.create("https://viacep.com.br/ws/");

    public CepResponse buscarCep(String cep) {
        return webClient
                .get()
                .uri(cep + "/json/")
                .retrieve()
                .bodyToMono(CepResponse.class)
                .block();
    }
}
