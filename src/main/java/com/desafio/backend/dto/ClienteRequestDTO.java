package com.desafio.backend.dto;


import java.util.List;
import javax.validation.constraints.*;

public class ClienteRequestDTO {

    @NotBlank
    @Size(min = 3, max = 100)
    @Pattern(regexp = "^[\\p{L}0-9 ]+$", 
             message = "O nome deve conter apenas letras, números e espaços.")
    private String nome;

    @NotBlank
    private String cpf;

    @NotNull
    private EnderecoDTO endereco;

    @NotEmpty
    private List<TelefoneDTO> telefones;

    @NotEmpty
    private List<EmailDTO> emails;

    public ClienteRequestDTO() {}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getCpf() {
		return cpf;
	}

	public void setCpf(String cpf) {
		this.cpf = cpf;
	}

	public EnderecoDTO getEndereco() {
		return endereco;
	}

	public void setEndereco(EnderecoDTO endereco) {
		this.endereco = endereco;
	}

	public List<TelefoneDTO> getTelefones() {
		return telefones;
	}

	public void setTelefones(List<TelefoneDTO> telefones) {
		this.telefones = telefones;
	}

	public List<EmailDTO> getEmails() {
		return emails;
	}

	public void setEmails(List<EmailDTO> emails) {
		this.emails = emails;
	}
    
}
