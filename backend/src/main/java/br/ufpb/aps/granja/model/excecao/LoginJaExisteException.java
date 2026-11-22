package br.ufpb.aps.granja.model.excecao;

public class LoginJaExisteException extends ConflitoException {
    public LoginJaExisteException(String login) {
        super("Já existe um usuário com o login " + login + ".");
    }
}
