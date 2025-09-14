package org.fesa.model;

public class Partida {
    private static Partida instancia;

    private Jogador jogador1;
    private Jogador jogador2;
    private Jogador jogadorAtual;

    private Partida() {}

    public static Partida getInstancia() {
        if (instancia == null) instancia = new Partida();
        return instancia;
    }

    public void iniciar(Jogador j1, Jogador j2) {
        this.jogador1 = j1;
        this.jogador2 = j2;
        this.jogadorAtual = j1;
    }

    public Jogador getJogador1() { return jogador1; }
    public Jogador getJogador2() { return jogador2; }

    public void alternarTurno() {
        jogadorAtual = (jogadorAtual == jogador1) ? jogador2 : jogador1;
    }

    public Jogador getJogadorAtual() {
        return jogadorAtual;
    }

    public boolean jogoAcabou() {
        return jogador1.perdeu() || jogador2.perdeu();
    }
}

