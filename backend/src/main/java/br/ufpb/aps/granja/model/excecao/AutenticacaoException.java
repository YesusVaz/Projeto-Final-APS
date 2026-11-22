package br.ufpb.aps.granja.model.excecao;

public class AutenticacaoException extends RegraDeNegocioException {
    public AutenticacaoException() {
        super("Login recusado: usuário inativo ou credenciais inválidas.");
    }

    protected AutenticacaoException(String mensagem) {
        super(mensagem);
    }
}
