package com.desafio.backend.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.desafio.backend.model.TipoTelefone;

public class TelefoneDTO {

    @NotBlank
    private String numero;

    @NotNull
    private TipoTelefone tipo;

    public TelefoneDTO() {}

	public String getNumero() {
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public TipoTelefone getTipo() {
		return tipo;
	}

	public void setTipo(TipoTelefone tipo) {
		this.tipo = tipo;
	}
	
}
