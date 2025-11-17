package com.desafio.backend.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.desafio.backend.dto.ClienteRequestDTO;
import com.desafio.backend.dto.ClienteResponseDTO;
import com.desafio.backend.dto.EmailDTO;
import com.desafio.backend.dto.EnderecoDTO;
import com.desafio.backend.dto.TelefoneDTO;
import com.desafio.backend.model.Cliente;
import com.desafio.backend.model.Emails;
import com.desafio.backend.model.Endereco;
import com.desafio.backend.model.Telefone;
import com.desafio.backend.model.TipoTelefone;
import com.desafio.backend.repository.ClienteRepository;
import com.desafio.backend.utils.Mascaras;

@Service
public class ClienteService {
	
    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    public List<Cliente> listarTodos() {
        return repository.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    public Cliente salvar(Cliente cliente) {

        normalizarDados(cliente);

        validarRegras(cliente, null);

        if (cliente.getTelefones() != null) {
            for (Telefone tel : cliente.getTelefones()) {
                tel.setCliente(cliente);
            }
        }
        
        if (cliente.getEmails() != null) {
            for (Emails e : cliente.getEmails()) {
                e.setCliente(cliente);
            }
        }

        return repository.save(cliente);
    }

    public Cliente atualizar(Long id, Cliente dados) {
        Cliente existente = buscarPorId(id);
        if (existente == null) {
            return null;
        }

        normalizarDados(dados);

        validarRegras(dados, id);

        existente.setNome(dados.getNome());
        existente.setCpf(dados.getCpf());
        existente.setEndereco(dados.getEndereco());

        existente.getTelefones().clear();
        if (dados.getTelefones() != null) {
            for (Telefone tel : dados.getTelefones()) {
                tel.setCliente(existente);
                existente.getTelefones().add(tel);
            }
        }

        existente.getEmails().clear();
        if (dados.getEmails() != null) {
            for (Emails e : dados.getEmails()) {
                e.setCliente(existente);
                existente.getEmails().add(e);
            }
        }

        return repository.save(existente);
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }

    private void normalizarDados(Cliente cliente) {

        if (cliente.getCpf() != null) {
            String cpfLimpo = apenasDigitos(cliente.getCpf());
            cliente.setCpf(cpfLimpo);
        }

        Endereco end = cliente.getEndereco();
        if (end != null) {
            if (end.getCep() != null) {
                String cepLimpo = apenasDigitos(end.getCep());
                end.setCep(cepLimpo);
            }
            if (end.getUf() != null) {
                end.setUf(end.getUf().toUpperCase());
            }
        }

        if (cliente.getTelefones() != null) {
            for (Telefone tel : cliente.getTelefones()) {
                if (tel.getNumero() != null) {
                    String numeroLimpo = apenasDigitos(tel.getNumero());
                    tel.setNumero(numeroLimpo);
                }
            }
        }

        if (cliente.getEmails() != null) {
            for (Emails e : cliente.getEmails()) {
                if (e.getEndereco() != null) {
                    e.setEndereco(e.getEndereco().trim());
                }
            }
        }
    }

    private void validarRegras(Cliente cliente, Long idAtual) {

        String cpf = cliente.getCpf();
        if (cpf == null || cpf.length() != 11) {
            throw new IllegalArgumentException("CPF deve conter exatamente 11 dígitos (sem máscara).");
        }

        boolean cpfJaExiste;
        if (idAtual == null) {
            cpfJaExiste = repository.existsByCpf(cpf);
        } else {
            cpfJaExiste = repository.existsByCpfAndIdNot(cpf, idAtual);
        }

        if (cpfJaExiste) {
            throw new IllegalArgumentException("Já existe um cliente cadastrado com esse CPF.");
        }

        Endereco end = cliente.getEndereco();
        if (end != null) {
            String cep = end.getCep();
            if (cep == null || cep.length() != 8 || !cep.matches("\\d+")) {
                throw new IllegalArgumentException("CEP deve conter exatamente 8 dígitos numéricos.");
            }
        }

        List<Telefone> telefones = cliente.getTelefones();
        if (telefones == null || telefones.isEmpty()) {
            throw new IllegalArgumentException("O cliente deve ter pelo menos um telefone.");
        }

        for (Telefone tel : telefones) {
            String numero = tel.getNumero();
            if (numero == null || !numero.matches("\\d+")) {
                throw new IllegalArgumentException("Telefone deve conter apenas dígitos.");
            }

            int tamanho = numero.length();
            TipoTelefone tipo = tel.getTipoTelefone();
            if (tipo == null) {
                throw new IllegalArgumentException("Tipo de telefone é obrigatório.");
            }

            switch (tipo) {
                case CELULAR:
                    if (tamanho != 11) {
                        throw new IllegalArgumentException("Telefone celular deve ter 11 dígitos (DDD + 9 + número).");
                    }
                    break;
                case RESIDENCIAL:
                case COMERCIAL:
                    if (tamanho != 10) {
                        throw new IllegalArgumentException("Telefone residencial/comercial deve ter 10 dígitos (DDD + número).");
                    }
                    break;
                default:
                    break;
            }
        }

        List<Emails> emails = cliente.getEmails();
        if (emails == null || emails.isEmpty()) {
            throw new IllegalArgumentException("O cliente deve ter pelo menos um e-mail.");
        }

        Set<String> emailsNorm = new HashSet<>();
        for (Emails e : emails) {
            String endereco = e.getEndereco();
            if (endereco == null || endereco.trim().isEmpty()) {
                throw new IllegalArgumentException("Endereço de e-mail é obrigatório.");
            }
            String normalizado = endereco.toLowerCase().trim();
            if (!emailsNorm.add(normalizado)) {
                throw new IllegalArgumentException("Não é permitido repetir o mesmo e-mail para o mesmo cliente.");
            }
        }
    }

    private String apenasDigitos(String valor) {
        if (valor == null) return null;
        return valor.replaceAll("\\D", "");
    }
    
    private Cliente fromDTO(ClienteRequestDTO dto) {

        Cliente c = new Cliente();
        c.setNome(dto.getNome());
        c.setCpf(dto.getCpf());
        
        if (dto.getEndereco() != null) {
            Endereco e = new Endereco();
            e.setCep(dto.getEndereco().getCep());
            e.setLogradouro(dto.getEndereco().getLogradouro());
            e.setBairro(dto.getEndereco().getBairro());
            e.setCidade(dto.getEndereco().getCidade());
            e.setUf(dto.getEndereco().getUf());
            e.setNumero(dto.getEndereco().getNumero());
            e.setComplemento(dto.getEndereco().getComplemento());
            c.setEndereco(e);
        }

        if (dto.getTelefones() != null) {
            List<Telefone> tels = dto.getTelefones()
                .stream()
                .map(t -> {
                    Telefone tel = new Telefone();
                    tel.setNumero(t.getNumero());
                    tel.setTipoTelefone(t.getTipo());
                    tel.setCliente(c);
                    return tel;
                })
                .collect(Collectors.toList());

            c.setTelefones(tels);
        }

        if (dto.getEmails() != null) {
            List<Emails> emails = dto.getEmails()
                .stream()
                .map(em -> {
                    Emails email = new Emails();
                    email.setEndereco(em.getEmails());
                    email.setCliente(c);
                    return email;
                })
                .collect(Collectors.toList());

            c.setEmails(emails);
        }

        return c;
    }
    
    private ClienteResponseDTO toDTO(Cliente c) {

        ClienteResponseDTO dto = new ClienteResponseDTO();

        dto.setId(c.getId());
        dto.setNome(c.getNome());
        dto.setCpf(Mascaras.mascaraCpf(c.getCpf()));

        if (c.getEndereco() != null) {
            EnderecoDTO end = new EnderecoDTO();
            end.setCep(Mascaras.mascaraCep(c.getEndereco().getCep()));
            end.setLogradouro(c.getEndereco().getLogradouro());
            end.setBairro(c.getEndereco().getBairro());
            end.setCidade(c.getEndereco().getCidade());
            end.setUf(c.getEndereco().getUf());
            end.setNumero(c.getEndereco().getNumero());
            end.setComplemento(c.getEndereco().getComplemento());
            dto.setEndereco(end);
        }

        if (c.getTelefones() != null) {
            List<TelefoneDTO> telefonesDTO = new ArrayList<>();

            for (Telefone t : c.getTelefones()) {
                TelefoneDTO tel = new TelefoneDTO();
                tel.setNumero(Mascaras.mascaraTelefone(t.getNumero()));
                tel.setTipo(t.getTipoTelefone());
                telefonesDTO.add(tel);
            }

            dto.setTelefones(telefonesDTO);
        }

        if (c.getEmails() != null) {
            List<EmailDTO> emailsDTO = new ArrayList<>();

            for (Emails e : c.getEmails()) {
                EmailDTO ed = new EmailDTO();
                ed.setEmails(e.getEndereco());
                emailsDTO.add(ed);
            }

            dto.setEmails(emailsDTO);
        }

        return dto;
    }
    
    public List<ClienteResponseDTO> listarTodosDTO() {
        List<Cliente> clientes = listarTodos();
        List<ClienteResponseDTO> dtos = new ArrayList<>();

        for (Cliente c : clientes) {
            dtos.add(toDTO(c));
        }

        return dtos;
    }

    public ClienteResponseDTO buscarDTO(Long id) {
        Cliente c = buscarPorId(id);
        if (c == null) {
            return null;
        }
        return toDTO(c);
    }

    public ClienteResponseDTO salvarDTO(ClienteRequestDTO dto) {
        Cliente entidade = fromDTO(dto);
        Cliente salvo = salvar(entidade);
        return toDTO(salvo);
    }

    public ClienteResponseDTO atualizarDTO(Long id, ClienteRequestDTO dto) {
        Cliente dados = fromDTO(dto);
        Cliente atualizado = atualizar(id, dados);
        if (atualizado == null) {
            return null;
        }
        return toDTO(atualizado);
    }
    
}