package org.fesa.model;

import java.util.List;

public class Jogador {
    private String nome;
    private Tabuleiro tabuleiro;
    private List<Navio> navios;

    public Jogador(String nome, Tabuleiro tabuleiro) {
        this.nome = nome;
        this.tabuleiro = tabuleiro;
        this.navios = tabuleiro.getNavios();
    }

    public String getNome() { return nome; }
    public Tabuleiro getTabuleiro() { return tabuleiro; }
    public List<Navio> getNavios() { return navios; }

    public boolean perdeu() {
        return tabuleiro.todosNaviosAfundados();
    }
}