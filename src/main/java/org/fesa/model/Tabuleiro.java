package org.fesa.model;

import java.util.ArrayList;
import java.util.List;

public class Tabuleiro {
    private int linhas;
    private int colunas;
    private Celula[][] grade;
    private List<Navio> navios;

    public Tabuleiro(int linhas, int colunas) {
        this.linhas = linhas;
        this.colunas = colunas;
        this.grade = new Celula[linhas][colunas];
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                grade[i][j] = new Celula(i, j);
            }
        }
        navios = new ArrayList<>();
    }

    public Celula getCelula(int linha, int coluna) {
        return grade[linha][coluna];
    }

    public int getLinhas() { return linhas; }
    public int getColunas() { return colunas; }
    public List<Navio> getNavios() { return navios; }

    public boolean isDentro(int linha, int coluna) {
        return linha >= 0 && linha < linhas && coluna >= 0 && coluna < colunas;
    }

    public boolean adicionarNavio(Navio navio, int linhaInicial, int colunaInicial, boolean horizontal) {
        int tamanho = navio.getTamanho();

        // checagem limites
        if (horizontal) {
            if (colunaInicial < 0 || colunaInicial + tamanho > colunas) return false;
        } else {
            if (linhaInicial < 0 || linhaInicial + tamanho > linhas) return false;
        }

        // checar sobreposição
        for (int i = 0; i < tamanho; i++) {
            int linha = horizontal ? linhaInicial : linhaInicial + i;
            int coluna = horizontal ? colunaInicial + i : colunaInicial;
            if (grade[linha][coluna].isOcupada()) {
                return false;
            }
        }

        // posiciona
        for (int i = 0; i < tamanho; i++) {
            int linha = horizontal ? linhaInicial : linhaInicial + i;
            int coluna = horizontal ? colunaInicial + i : colunaInicial;
            grade[linha][coluna].ocupar(navio);
        }

        // marcar navio como colocado (não adiciona à lista aqui)
        navio.setColocado(true);

        return true;
    }

    public boolean todosNaviosAfundados() {
        for (Navio n : navios) {
            if (!n.isAfundado()) return false;
        }
        return true;
    }
}