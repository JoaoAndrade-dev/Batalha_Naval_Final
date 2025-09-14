package org.fesa.model;

public class Celula {
    private int linha;
    private int coluna;
    private boolean ocupada;   // true se tem parte de navio
    private boolean atingida;  // true se já foi atacada
    private Navio navio;       // referência ao navio (se houver)

    public Celula(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
        this.ocupada = false;
        this.atingida = false;
        this.navio = null;
    }

    public boolean isOcupada() { return ocupada; }
    public boolean isAtingida() { return atingida; }
    public Navio getNavio() { return navio; }

    public void ocupar(Navio navio) {
        this.ocupada = true;
        this.navio = navio;
    }

    public void atingir() {
        this.atingida = true;
        if (navio != null) navio.receberDano();
    }
}