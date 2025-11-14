package com.socialnetwork.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PostRequest {
    
    @NotBlank(message = "Conteúdo do post é obrigatório")
    @Size(max = 2000, message = "Post deve ter no máximo 2000 caracteres")
    private String conteudo;
    
    public PostRequest() {}
    
    public PostRequest(String conteudo) {
        this.conteudo = conteudo;
    }
    
    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
}