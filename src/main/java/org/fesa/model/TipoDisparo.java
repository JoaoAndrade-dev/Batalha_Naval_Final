package org.fesa.model;

public enum TipoDisparo {

    SIMPLES("Tiro Simples") {
        @Override
        public void executar(Tabuleiro tabuleiro, int linha, int coluna, boolean horizontal) {
            if (tabuleiro.isDentro(linha, coluna)) {
                tabuleiro.getCelula(linha, coluna).atingir();
            }
        }
    },

    DUPLO("Tiro Duplo") {
        @Override
        public void executar(Tabuleiro tabuleiro, int linha, int coluna, boolean horizontal) {
            if (tabuleiro.isDentro(linha, coluna)) {
                tabuleiro.getCelula(linha, coluna).atingir();
            }
            if (horizontal) {
                if (tabuleiro.isDentro(linha, coluna + 1)) {
                    tabuleiro.getCelula(linha, coluna + 1).atingir();
                }
            } else {
                if (tabuleiro.isDentro(linha + 1, coluna)) {
                    tabuleiro.getCelula(linha + 1, coluna).atingir();
                }
            }
        }
    },

    EXPLOSIVO("Tiro Explosivo") {
        @Override
        public void executar(Tabuleiro tabuleiro, int linha, int coluna, boolean horizontal) {
            for (int i = linha - 1; i <= linha + 1; i++) {
                for (int j = coluna - 1; j <= coluna + 1; j++) {
                    if (tabuleiro.isDentro(i, j)) {
                        tabuleiro.getCelula(i, j).atingir();
                    }
                }
            }
        }
    };

    private final String descricao;

    TipoDisparo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    // >>> ESSA LINHA É ESSENCIAL <<<
    public abstract void executar(Tabuleiro tabuleiro, int linha, int coluna, boolean horizontal);
}