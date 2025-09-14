package org.fesa.model;

public class PortaAvioes extends Navio {
    public PortaAvioes(NivelDificuldade nivel) {
        super("Porta-aviões", 6);
        configurarTiros(nivel, true, true, true);
    }
}
