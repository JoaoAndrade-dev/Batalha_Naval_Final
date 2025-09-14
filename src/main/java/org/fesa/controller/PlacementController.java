package org.fesa.controller;

import org.fesa.model.*;

public class PlacementController {

    public boolean posicionarNavio(Jogador jogador, Navio navio, int linha, int coluna, boolean horizontal) {

        return jogador.getTabuleiro().adicionarNavio(navio, linha, coluna, horizontal);
    }
}