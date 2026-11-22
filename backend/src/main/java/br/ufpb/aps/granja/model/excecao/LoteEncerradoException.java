package br.ufpb.aps.granja.model.excecao;

public class LoteEncerradoException extends ConflitoException {
    public LoteEncerradoException(String codigoLote) {
        super("O lote " + codigoLote + " está encerrado e não aceita novos registros.");
    }
}
