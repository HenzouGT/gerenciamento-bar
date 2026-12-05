/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ufmt.br.com.gerenciamentobar.fornecedor;

/**
 *
 * @author HenzouGT
 */
public class Fornecedor {
    private Long id;
    private String nome;
    private String cnpj;
    private String telefone;
    private String email;
    private boolean ativo;

    public Fornecedor(
        String nome,
        String cnpj,
        String telefone,
        String email
    ) {
        this.nome = validarNome(nome);
        this.cnpj = validarCnpj(cnpj);
        this.telefone = validarTelefone(telefone);
        this.email = validarEmail(email);
        this.ativo = true;
    }

    public void setId(Long id) {
        this.id = validarId(id);
    }

    public Long getId() {
        return id;
    }

    public void setNome(String nome) {
        this.nome = validarNome(nome);
    }

    public String getNome() {
        return nome;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = validarCnpj(cnpj);
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setTelefone(String telefone) {
        this.telefone = validarTelefone(telefone);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setEmail(String email) {
        this.email = validarEmail(email);
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void ativar() {
        ativo = true;
    }

    public void desativar() {
        ativo = false;
    }

    private String validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                "O nome do fornecedor é obrigatório."
            );
        }

        String nomeNormalizado = nome.trim();

        if (nomeNormalizado.length() > 150) {
            throw new IllegalArgumentException(
                "O nome deve possuir no máximo 150 caracteres."
            );
        }

        return nomeNormalizado;
    }

    private String validarCnpj(String cnpj) {
        if (cnpj == null || cnpj.isBlank()) {
            throw new IllegalArgumentException(
                "O CNPJ é obrigatório."
            );
        }

        if (!cnpj.matches("[0-9]{14}")) {
            throw new IllegalArgumentException(
                "O CNPJ deve conter exatamente 14 números."
            );
        }

        return cnpj;
    }

    private String validarTelefone(String telefone) {
        if (telefone == null) {
            return null;
        }

        String telefoneNormalizado = telefone.trim();

        if (telefoneNormalizado.length() > 20) {
            throw new IllegalArgumentException(
                "O telefone deve possuir no máximo 20 caracteres."
            );
        }

        return telefoneNormalizado;
    }

    private String validarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                "O e-mail é obrigatório."
            );
        }

        String emailNormalizado = email.trim();

        if (emailNormalizado.length() > 150) {
            throw new IllegalArgumentException(
                "O e-mail deve possuir no máximo 150 caracteres."
            );
        }

        if (!emailNormalizado.contains("@")) {
            throw new IllegalArgumentException(
                "Informe um e-mail válido."
            );
        }

        return emailNormalizado;
    }

    private Long validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                "O ID do fornecedor é inválido."
            );
        }

        return id;
    }
}
