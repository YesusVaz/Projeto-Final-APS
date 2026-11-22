package br.ufpb.aps.granja.model.excecao;

public class NaoEncontradoException extends RegraDeNegocioException {
    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
