package org.fesa.controller;

import org.fesa.model.*;

import javax.swing.*;
import java.awt.*;
import java.util.*;

import javax.swing.*;
import java.util.List;

public class GameController {

    private final Partida partida;
    private NivelDificuldade nivelPartida;

    public GameController() {
        this.partida = Partida.getInstancia();
    }

    public void iniciarJogo(Jogador j1, Jogador j2, NivelDificuldade nivel) {
        this.nivelPartida = nivel;
        partida.iniciar(j1, j2);
    }

    public NivelDificuldade getNivelPartida() { return nivelPartida; }

    public Jogador getJogadorAtual() { return partida.getJogadorAtual(); }
    public Jogador getJogador1() { return partida.getJogador1(); }
    public Jogador getJogador2() { return partida.getJogador2(); }

    // ----------------- gerenciamento de tiros pendentes (radar delay) -----------------
    private static class PendingShot {
        int linha, coluna;
        Jogador alvo;
        PendingShot(int l, int c, Jogador a) { linha = l; coluna = c; alvo = a; }
    }
    private final java.util.List<PendingShot> pendingShots = new ArrayList<>();
    private int completedRoundsByPlayer2 = 0; // incrementa quando Player2 atira (completa uma rodada)

    /**
     * Retorna true se existe um tiro pendente (não revelado) para a célula do jogador alvo.
     */
    public boolean isPendingShot(Jogador alvo, int linha, int coluna) {
        for (PendingShot ps : pendingShots) {
            if (ps.alvo == alvo && ps.linha == linha && ps.coluna == coluna) return true;
        }
        return false;
    }

    private void revealAllPendingShotsIfNeeded() {
        if (pendingShots.isEmpty()) return;
        if (completedRoundsByPlayer2 < 3) return;

        int totalHits = 0;
        Set<String> naviosAfundados = new LinkedHashSet<>();

        // aplicar todos os pending shots
        for (PendingShot ps : pendingShots) {
            Celula cell = ps.alvo.getTabuleiro().getCelula(ps.linha, ps.coluna);
            if (!cell.isAtingida()) {
                cell.atingir();
                if (cell.isOcupada()) totalHits++;
                if (cell.getNavio() != null && cell.getNavio().isAfundado()) {
                    naviosAfundados.add(cell.getNavio().getNome());
                }
            }
        }

        // limpar pendentes e resetar contador
        pendingShots.clear();
        completedRoundsByPlayer2 = 0;

        // mostrar popup único com resumo
        StringBuilder sb = new StringBuilder();
        sb.append("3 rodadas concluídas — disparos revelados no radar!\n");
        sb.append("Acertos revelados: ").append(totalHits).append("\n");
        if (naviosAfundados.isEmpty()) sb.append("Navios afundados: nenhum");
        else {
            sb.append("Navios afundados:\n");
            for (String n : naviosAfundados) sb.append(" - ").append(n).append("\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString());

        // checar se alguém perdeu após a revelação
        if (partida.getJogador1().perdeu() || partida.getJogador2().perdeu()) {
            Jogador vencedor = partida.getJogador1().perdeu() ? partida.getJogador2() : partida.getJogador1();
            JOptionPane.showMessageDialog(null, "O jogador " + vencedor.getNome() + " venceu!");
        }
    }

    // ----------------- lógica de posicionamento / disparo normal -----------------

    public boolean posicionarNavio(Jogador jogador, Navio navio, int linha, int coluna, boolean horizontal) {
        boolean ok = jogador.getTabuleiro().adicionarNavio(navio, linha, coluna, horizontal);
        if (ok) navio.setColocado(true);
        return ok;
    }

    public void realizarTiro(Jogador atirador, Navio navioQueAtira, TipoDisparo tipo,
                             int linha, int coluna, boolean orientHorizontal) {
        if (navioQueAtira == null) {
            JOptionPane.showMessageDialog(null, "Selecione um navio para disparar.");
            return;
        }
        if (!navioQueAtira.podeAtirar(tipo)) {
            JOptionPane.showMessageDialog(null, "Este navio não possui munição para este tipo de tiro.");
            return;
        }

        Jogador alvoJogador = getOutroJogador(atirador);
        Tabuleiro alvoTab = alvoJogador.getTabuleiro();

        java.util.List<Point> alvos = calcularAlvos(tipo, linha, coluna, orientHorizontal, alvoTab);

        boolean acertou = false;
        Set<String> naviosAfundados = new LinkedHashSet<>();

        for (Point p : alvos) {
            int c = p.x, l = p.y;
            Celula cell = alvoTab.getCelula(l, c);
            boolean antes = cell.isAtingida();
            cell.atingir();
            if (!antes && cell.isOcupada()) acertou = true;
            if (cell.getNavio() != null && cell.getNavio().isAfundado()) naviosAfundados.add(cell.getNavio().getNome());
        }

        navioQueAtira.consumirTiro(tipo);

        JOptionPane.showMessageDialog(null, acertou ? "Acertou!" : "Errou!");
        for (String nome : naviosAfundados) {
            JOptionPane.showMessageDialog(null, "O navio " + nome + " foi afundado!");
        }

        if (alvoJogador.perdeu()) {
            JOptionPane.showMessageDialog(null, "O jogador " + atirador.getNome() + " venceu!");
            return;
        }

        partida.alternarTurno();
    }

    public java.util.List<Point> realizarTiroComAtrasoRadar(Jogador atirador, Navio navioQueAtira, TipoDisparo tipo,
                                                            int linha, int coluna, boolean orientHorizontal, int rodadaAtual) {
        if (navioQueAtira == null || !navioQueAtira.podeAtirar(tipo)) {
            return new java.util.ArrayList<>();
        }

        Jogador alvoJogador = getOutroJogador(atirador);
        Tabuleiro alvoTab = alvoJogador.getTabuleiro();

        java.util.List<Point> alvos = calcularAlvos(tipo, linha, coluna, orientHorizontal, alvoTab);

        // registrar pendentes (não aplicar cell.atingir aqui)
        for (Point p : alvos) {
            pendingShots.add(new PendingShot(p.y, p.x, alvoJogador));
        }

        // consumir tiro e alternar turno
        navioQueAtira.consumirTiro(tipo);
        partida.alternarTurno();

        // se quem atirou foi player2, conta como fim de rodada completa
        if (atirador == partida.getJogador2()) {
            completedRoundsByPlayer2++;
            // quando alcançar 3 rodadas completas, revelar
            if (completedRoundsByPlayer2 >= 3) {
                revealAllPendingShotsIfNeeded();
            }
        }

        return alvos;
    }

    private java.util.List<Point> calcularAlvos(TipoDisparo tipo, int linha, int coluna,
                                                boolean orientHorizontal, Tabuleiro alvoTab) {
        java.util.List<Point> alvos = new java.util.ArrayList<>();
        if (tipo == TipoDisparo.SIMPLES) {
            if (alvoTab.isDentro(linha, coluna)) alvos.add(new Point(coluna, linha));
        } else if (tipo == TipoDisparo.DUPLO) {
            if (alvoTab.isDentro(linha, coluna)) alvos.add(new Point(coluna, linha));
            if (orientHorizontal) {
                if (alvoTab.isDentro(linha, coluna + 1)) alvos.add(new Point(coluna + 1, linha));
                else if (alvoTab.isDentro(linha, coluna - 1)) alvos.add(new Point(coluna - 1, linha));
            } else {
                if (alvoTab.isDentro(linha + 1, coluna)) alvos.add(new Point(coluna, linha + 1));
                else if (alvoTab.isDentro(linha - 1, coluna)) alvos.add(new Point(coluna, linha - 1));
            }
        } else if (tipo == TipoDisparo.EXPLOSIVO) {
            for (int i = linha - 1; i <= linha + 1; i++) {
                for (int j = coluna - 1; j <= coluna + 1; j++) {
                    if (alvoTab.isDentro(i, j)) alvos.add(new Point(j, i));
                }
            }
        }
        return alvos;
    }

    private Jogador getOutroJogador(Jogador j) {
        if (j == partida.getJogador1()) return partida.getJogador2();
        return partida.getJogador1();
    }

    public void criarNaviosParaJogador(Jogador jogador, NivelDificuldade nivel) {
        List<Navio> lista = jogador.getTabuleiro().getNavios();
        lista.clear();
        if (nivel == NivelDificuldade.FACIL) {
            lista.add(new PortaAvioes(nivel));
            lista.add(new Cruzador(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Destroier(nivel));
            lista.add(new Destroier(nivel));
            lista.add(new Submarino(nivel));
            lista.add(new Submarino(nivel));
        } else if (nivel == NivelDificuldade.MEDIO) {
            lista.add(new PortaAvioes(nivel));
            lista.add(new Cruzador(nivel));
            lista.add(new Cruzador(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Destroier(nivel));
            lista.add(new Destroier(nivel));
            lista.add(new Submarino(nivel));
            lista.add(new Submarino(nivel));
            lista.add(new Submarino(nivel));
        } else {
            lista.add(new PortaAvioes(nivel));
            lista.add(new PortaAvioes(nivel));
            lista.add(new Cruzador(nivel));
            lista.add(new Cruzador(nivel));
            lista.add(new Cruzador(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Fragata(nivel));
            lista.add(new Destroier(nivel));
            lista.add(new Destroier(nivel));
            lista.add(new Destroier(nivel));
            lista.add(new Destroier(nivel));
            lista.add(new Submarino(nivel));
            lista.add(new Submarino(nivel));
            lista.add(new Submarino(nivel));
            lista.add(new Submarino(nivel));
            lista.add(new Submarino(nivel));
        }
    }
}