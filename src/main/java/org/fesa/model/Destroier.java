package org.fesa.model;

public class Destroier extends Navio {
    public Destroier(NivelDificuldade nivel) {
        super("Destróier", 3);
        configurarTiros(nivel, true, false, false);
    }
}