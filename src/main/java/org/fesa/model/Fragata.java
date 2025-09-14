package org.fesa.model;

public class Fragata extends Navio {
    public Fragata(NivelDificuldade nivel) {
        super("Fragata", 4);
        configurarTiros(nivel, true, true, false);
    }
}