package br.ufpb.aps.granja.model.excecao;

public class EmailJaExisteException extends ConflitoException {
    public EmailJaExisteException(String email) {
        super("Já existe um usuário com o e-mail " + email + ".");
    }
}
