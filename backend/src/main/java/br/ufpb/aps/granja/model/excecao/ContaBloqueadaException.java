package br.ufpb.aps.granja.model.excecao;

public class ContaBloqueadaException extends AutenticacaoException {
    public ContaBloqueadaException(long minutosRestantes) {
        super("Muitas tentativas de login sem sucesso. Tente de novo em " + minutosRestantes + " minuto(s).");
    }
}
