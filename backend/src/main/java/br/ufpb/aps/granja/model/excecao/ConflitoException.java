package br.ufpb.aps.granja.model.excecao;

public class ConflitoException extends RegraDeNegocioException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
