package br.ufpb.aps.granja.model.excecao;

public class AcessoNegadoException extends RegraDeNegocioException {
    public AcessoNegadoException(String perfil, String acao) {
        super("O perfil " + perfil + " não tem permissão para a ação " + acao + ".");
    }
}
