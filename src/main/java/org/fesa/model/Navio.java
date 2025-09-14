package org.fesa.model;


import java.util.Map;
import java.util.EnumMap;
/**
 * Classe abstrata para representar navios.
 */
public abstract class Navio {
    protected String nome;
    protected int tamanho;
    protected int partesRestantes;

    // Flag se já foi posicionado no tabuleiro
    protected boolean colocado = false;

    // mapa de tiros permitidos e quantos restam
    protected Map<TipoDisparo,Integer> tirosRestantes = new EnumMap<>(TipoDisparo.class);

    public Navio(String nome, int tamanho) {
        this.nome = nome;
        this.tamanho = tamanho;
        this.partesRestantes = tamanho;
    }

    public String getNome() { return nome; }
    public int getTamanho() { return tamanho; }
    public boolean isAfundado() { return partesRestantes <= 0; }

    public void receberDano() {
        if (partesRestantes > 0) partesRestantes--;
    }

    // colocado / não colocado
    public boolean isColocado() { return colocado; }
    public void setColocado(boolean colocado) { this.colocado = colocado; }

    public boolean podeAtirar(TipoDisparo tipo) {
        Integer qtd = tirosRestantes.get(tipo);
        return qtd != null && qtd > 0;
    }

    public void consumirTiro(TipoDisparo tipo) {
        Integer qtd = tirosRestantes.get(tipo);
        if (qtd != null && qtd > 0 && qtd != Integer.MAX_VALUE) {
            tirosRestantes.put(tipo, qtd - 1);
        }
    }

    public int getTirosRestantes(TipoDisparo tipo) {
        return tirosRestantes.getOrDefault(tipo, 0);
    }

    protected void configurarTiros(NivelDificuldade nivel,
                                   boolean podeSimples,
                                   boolean podeDuplo,
                                   boolean podeExplosivo) {
        if (podeSimples) {
            tirosRestantes.put(TipoDisparo.SIMPLES, Integer.MAX_VALUE);
        }
        if (podeDuplo) {
            int qtd = (nivel == NivelDificuldade.FACIL) ? Integer.MAX_VALUE :
                    (nivel == NivelDificuldade.MEDIO) ? 3 : 1;
            tirosRestantes.put(TipoDisparo.DUPLO, qtd);
        }
        if (podeExplosivo) {
            int qtd = (nivel == NivelDificuldade.FACIL) ? Integer.MAX_VALUE :
                    (nivel == NivelDificuldade.MEDIO) ? 3 : 1;
            tirosRestantes.put(TipoDisparo.EXPLOSIVO, qtd);
        }
    }

    @Override
    public String toString() {
        return nome + " (" + tamanho + ")";
    }
}