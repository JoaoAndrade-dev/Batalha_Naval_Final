package org.fesa.model;

public class Submarino extends Navio {
    public Submarino(NivelDificuldade nivel) {
        super("Submarino", 2);
        configurarTiros(nivel, true, false, false);
    }
}