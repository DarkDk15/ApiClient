package com.desafio.backend.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

public class EmailDTO {

    @NotBlank
    @Email
    private String emails;

    public EmailDTO() {}

	public String getEmails() {
		return emails;
	}

	public void setEmails(String emails) {
		this.emails = emails;
	}
	
}
