package br.ufpb.aps.granja.model;

import java.util.Objects;

public class Usuario {

    private final Long id;
    private final String login;
    private String email;
    private String nome;
    private final String senhaHash;
    private Perfil perfil;
    private boolean ativo = true;

    public Usuario(Long id, String login, String email, String nome, String senhaHash, Perfil perfil) {
        this.id = id;
        this.login = Objects.requireNonNull(login, "login");
        this.email = Objects.requireNonNull(email, "email");
        this.nome = Objects.requireNonNull(nome, "nome");
        this.senhaHash = Objects.requireNonNull(senhaHash, "senhaHash");
        this.perfil = Objects.requireNonNull(perfil, "perfil");
    }

    public void atualizarDados(String nome, String email, Perfil perfil) {
        this.nome = Objects.requireNonNull(nome, "nome");
        this.email = Objects.requireNonNull(email, "email");
        this.perfil = Objects.requireNonNull(perfil, "perfil");
    }

    public boolean podeExecutar(Acao acao) {
        return ativo && perfil.permite(acao);
    }

    public void inativar() {
        ativo = false;
    }

    public void ativar() {
        ativo = true;
    }

    public Long id() { return id; }
    public String login() { return login; }
    public String email() { return email; }
    public String nome() { return nome; }
    public String senhaHash() { return senhaHash; }
    public Perfil perfil() { return perfil; }
    public boolean ativo() { return ativo; }
}
