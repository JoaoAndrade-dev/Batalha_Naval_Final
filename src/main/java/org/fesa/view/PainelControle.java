package org.fesa.view;

import org.fesa.controller.GameController;
import org.fesa.controller.GameController.*;
import org.fesa.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;

public class PainelControle extends JPanel {

    private final GameController controller;
    private Jogador jogador;
    private final PainelTabuleiro painelTabuleiro;

    private final JLabel labelVez;
    private final JLabel labelNaviosRestantes;
    private final JComboBox<Navio> comboNavios;

    private final JCheckBox chkSimples;
    private final JCheckBox chkDuplo;
    private final JCheckBox chkExplosivo;

    private final JRadioButton rbHorizontal;
    private final JRadioButton rbVertical;

    private TipoDisparo tipoSelecionado = TipoDisparo.SIMPLES;

    public PainelControle(GameController controller, Jogador jogador, PainelTabuleiro painelTabuleiro) {
        this.controller = controller;
        this.jogador = jogador;
        this.painelTabuleiro = painelTabuleiro;

        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;

        labelVez = new JLabel("Vez: " + jogador.getNome(), SwingConstants.CENTER);
        labelVez.setFont(new Font("SansSerif", Font.BOLD, 14));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 3;
        add(labelVez, c);

        labelNaviosRestantes = new JLabel("Navios: " + contarNaviosRestantes(), SwingConstants.CENTER);
        c.gridy = 1;
        add(labelNaviosRestantes, c);

        c.gridwidth = 1;
        c.gridy = 2; c.gridx = 0;
        add(new JLabel("Navio:"), c);
        comboNavios = new JComboBox<>();
        c.gridx = 1; c.gridwidth = 2;
        add(comboNavios, c);
        c.gridwidth = 1;

        // linha dos tipos de tiro (check boxes)
        c.gridy = 3; c.gridx = 0;
        chkSimples = new JCheckBox();
        chkDuplo = new JCheckBox();
        chkExplosivo = new JCheckBox();

        chkSimples.setSelected(true);
        chkSimples.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                chkDuplo.setSelected(false);
                chkExplosivo.setSelected(false);
                tipoSelecionado = TipoDisparo.SIMPLES;
                aplicarSelecaoAtual();
            }
        });
        chkDuplo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                chkSimples.setSelected(false);
                chkExplosivo.setSelected(false);
                tipoSelecionado = TipoDisparo.DUPLO;
                aplicarSelecaoAtual();
            }
        });
        chkExplosivo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                chkSimples.setSelected(false);
                chkDuplo.setSelected(false);
                tipoSelecionado = TipoDisparo.EXPLOSIVO;
                aplicarSelecaoAtual();
            }
        });

        JPanel tiposPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5,0));
        tiposPanel.add(chkSimples);
        tiposPanel.add(chkDuplo);
        tiposPanel.add(chkExplosivo);

        c.gridx = 0; c.gridwidth = 3;
        add(tiposPanel, c);
        c.gridwidth = 1;

        // Orientação
        c.gridy = 4; c.gridx = 0;
        rbHorizontal = new JRadioButton("Horizontal", true);
        rbVertical = new JRadioButton("Vertical");
        ButtonGroup g = new ButtonGroup();
        g.add(rbHorizontal); g.add(rbVertical);
        JPanel pOri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pOri.add(rbHorizontal); pOri.add(rbVertical);
        c.gridx = 1; c.gridwidth = 2;
        add(pOri, c);
        c.gridwidth = 1;

        comboNavios.addActionListener(e -> aplicarSelecaoAtual());
        rbHorizontal.addActionListener(e -> aplicarSelecaoAtual());
        rbVertical.addActionListener(e -> aplicarSelecaoAtual());

        painelTabuleiro.setOnNavioPosicionadoListener(this::atualizarCombosSeguindoFase);

        atualizarCombosSeguindoFase();

        Timer timer = new Timer(400, ev -> {
            labelNaviosRestantes.setText("Navios: " + contarNaviosRestantes());
            labelVez.setText("Vez: " + controller.getJogadorAtual().getNome());
            atualizarTextosCheckBoxes();
        });
        timer.start();
    }

    private void atualizarCombosSeguindoFase() {
        comboNavios.removeAllItems();
        if (painelTabuleiro != null && painelTabuleiro.faseAtual == PainelTabuleiro.FaseJogo.POSICIONANDO) {
            for (Navio n : jogador.getTabuleiro().getNavios()) {
                if (!n.isColocado()) comboNavios.addItem(n);
            }
            chkSimples.setEnabled(false);
            chkDuplo.setEnabled(false);
            chkExplosivo.setEnabled(false);
        } else {
            for (Navio n : jogador.getTabuleiro().getNavios()) {
                if (!n.isAfundado()) comboNavios.addItem(n);
            }
            chkSimples.setEnabled(true);
            chkDuplo.setEnabled(true);
            chkExplosivo.setEnabled(true);
        }
        aplicarSelecaoAtual();
        atualizarTextosCheckBoxes();
    }

    private int contarNaviosRestantes() {
        int cont = 0;
        for (Navio n : jogador.getTabuleiro().getNavios()) {
            if (!n.isAfundado()) cont++;
        }
        return cont;
    }

    private void aplicarSelecaoAtual() {
        Navio navio = (Navio) comboNavios.getSelectedItem();
        boolean horizontal = rbHorizontal.isSelected();

        if (painelTabuleiro != null) {
            painelTabuleiro.setNavioSelecionado(navio);
            painelTabuleiro.setTipoDisparoSelecionado(tipoSelecionado);
            painelTabuleiro.setHorizontalSelecionado(horizontal);
        }

        atualizarTextosCheckBoxes();
    }

    private void atualizarTextosCheckBoxes() {
        Navio navio = (Navio) comboNavios.getSelectedItem();
        if (navio == null) {
            chkSimples.setText("Simples");
            chkDuplo.setText("Duplo");
            chkExplosivo.setText("Explosivo");
            return;
        }
        chkSimples.setText("Simples (" + formatarQtd(navio.getTirosRestantes(TipoDisparo.SIMPLES)) + ")");
        chkDuplo.setText("Duplo (" + formatarQtd(navio.getTirosRestantes(TipoDisparo.DUPLO)) + ")");
        chkExplosivo.setText("Explosivo (" + formatarQtd(navio.getTirosRestantes(TipoDisparo.EXPLOSIVO)) + ")");
    }

    private String formatarQtd(int qtd) {
        return qtd == Integer.MAX_VALUE ? "∞" : String.valueOf(qtd);
    }

    public void setJogador(Jogador jogador) {
        this.jogador = jogador;
        atualizarCombosSeguindoFase();
    }
}