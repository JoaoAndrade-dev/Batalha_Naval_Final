package org.fesa.model;

public class Cruzador extends Navio {
    public Cruzador(NivelDificuldade nivel) {
        super("Cruzador", 5);
        configurarTiros(nivel, true, true, false);
    }
}