package org.fesa.view;

import org.fesa.controller.GameController;
import org.fesa.controller.GameController.*;
import org.fesa.model.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


public class PainelTabuleiro extends JPanel {

    public enum FaseJogo { POSICIONANDO, ATIRANDO }

    private final GameController controller;
    private Jogador tabuleiroDono;

    private Navio navioSelecionado;
    private TipoDisparo tipoDisparoSelecionado;
    private boolean horizontalSelecionado = true;

    public FaseJogo faseAtual = FaseJogo.POSICIONANDO;
    private boolean ocultarNavios = false;

    private Runnable onNavioPosicionadoListener;
    private Runnable onTiroEfetuadoListener;

    // hover
    private Point celulaHover = null;

    public PainelTabuleiro(GameController controller, Jogador tabuleiroDono) {
        this.controller = controller;
        this.tabuleiroDono = tabuleiroDono;

        setBackground(Color.WHITE);

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int cellSize = calcularCellSize();
                int linha = e.getY() / cellSize;
                int coluna = e.getX() / cellSize;
                celulaHover = new Point(coluna, linha);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                celulaHover = null;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int cellSize = calcularCellSize();
                int linha = e.getY() / cellSize;
                int coluna = e.getX() / cellSize;

                if (faseAtual == FaseJogo.POSICIONANDO) {
                    if (navioSelecionado == null) {
                        JOptionPane.showMessageDialog(PainelTabuleiro.this, "Selecione um navio antes de posicionar.");
                        return;
                    }
                    boolean ok = controller.posicionarNavio(tabuleiroDono, navioSelecionado, linha, coluna, horizontalSelecionado);
                    if (ok && onNavioPosicionadoListener != null) onNavioPosicionadoListener.run();
                    repaint();
                    return;
                }

                if (faseAtual == FaseJogo.ATIRANDO) {
                    if (navioSelecionado == null || tipoDisparoSelecionado == null) {
                        JOptionPane.showMessageDialog(PainelTabuleiro.this, "Selecione embarcação e tipo de tiro antes de atirar.");
                        return;
                    }

                    Jogador atirador = controller.getJogadorAtual();

                    if (controller.getNivelPartida() == NivelDificuldade.DIFICIL) {
                        // registro de pendentes no controller (ele decide revelar quando chegar a 3 rodadas completas)
                        controller.realizarTiroComAtrasoRadar(
                                atirador, navioSelecionado, tipoDisparoSelecionado,
                                linha, coluna, horizontalSelecionado, 0);
                    } else {
                        controller.realizarTiro(atirador, navioSelecionado, tipoDisparoSelecionado,
                                linha, coluna, horizontalSelecionado);
                    }

                    repaint();
                    if (onTiroEfetuadoListener != null) onTiroEfetuadoListener.run();
                }
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    public void setNavioSelecionado(Navio navio) { this.navioSelecionado = navio; }
    public void setTipoDisparoSelecionado(TipoDisparo tipo) { this.tipoDisparoSelecionado = tipo; }
    public void setHorizontalSelecionado(boolean horizontal) { this.horizontalSelecionado = horizontal; }
    public void setFaseAtual(FaseJogo fase) { this.faseAtual = fase; }
    public void setOcultarNavios(boolean ocultar) { this.ocultarNavios = ocultar; }
    public void setTabuleiroDono(Jogador dono) {
        this.tabuleiroDono = dono;
        revalidate();
        repaint();
    }
    public void setOnNavioPosicionadoListener(Runnable listener) { this.onNavioPosicionadoListener = listener; }
    public void setOnTiroEfetuadoListener(Runnable listener) { this.onTiroEfetuadoListener = listener; }

    private int calcularCellSize() {
        Tabuleiro tab = tabuleiroDono.getTabuleiro();
        int w = getWidth();
        int h = getHeight();
        int cellW = w / tab.getColunas();
        int cellH = h / tab.getLinhas();
        return Math.max(10, Math.min(cellW, cellH));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Tabuleiro tab = tabuleiroDono.getTabuleiro();
        int cellSize = calcularCellSize();

        for (int i = 0; i < tab.getLinhas(); i++) {
            for (int j = 0; j < tab.getColunas(); j++) {
                Celula c = tab.getCelula(i, j);
                boolean mostrarNavio = !ocultarNavios || c.isAtingida();

                // verifica se pendente perguntando ao controller (estado centralizado)
                boolean pendente = controller.isPendingShot(tabuleiroDono, i, j);

                Color cor;
                if (pendente) {
                    cor = Color.LIGHT_GRAY; // pendente radar
                } else if (c.isAtingida() && c.isOcupada()) {
                    cor = Color.RED;
                } else if (c.isAtingida() && !c.isOcupada()) {
                    cor = Color.CYAN;
                } else if (c.isOcupada() && mostrarNavio) {
                    cor = Color.DARK_GRAY;
                } else {
                    cor = new Color(30, 144, 255);
                }

                // highlight hover
                if (celulaHover != null && celulaHover.x == j && celulaHover.y == i) {
                    cor = cor.brighter();
                }

                g.setColor(cor);
                g.fillRect(j * cellSize, i * cellSize, cellSize, cellSize);
                g.setColor(Color.BLACK);
                g.drawRect(j * cellSize, i * cellSize, cellSize, cellSize);
            }
        }
    }
}