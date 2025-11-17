package com.desafio.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.desafio.backend.model.Cliente;


public interface ClienteRepository extends JpaRepository<Cliente, Long> {
	
    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, Long id);
	
}
