package com.desafio.backend.utils;

public class Mascaras {
	
	public static String limpar (String valor) {
		return valor == null ? null : valor.replaceAll("\\D",""); 
	}
	
	public static String mascaraCpf (String cpf) {
		cpf = cpf.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})","$1.$2.$3-$4");
		return cpf;
	}
	
	public static String mascaraCep (String cep) {
		cep = cep.replaceAll("(\\d{5})(\\d{3})", "$1-$2");
		return cep;
	}
	
	public static String mascaraTelefone(String numero) {
	    if (numero == null) return null;

	    if (numero.length() == 11) {
	        return numero.replaceAll("(\\d{2})(\\d{5})(\\d{4})", "$1 $2-$3");
	    }

	    if (numero.length() == 10) {
	        return numero.replaceAll("(\\d{2})(\\d{4})(\\d{4})", "$1 $2-$3");
	    }

	    return numero;
	}
		
}
