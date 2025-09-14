package org.fesa.view;

import org.fesa.controller.GameController;
import org.fesa.controller.GameController.*;
import org.fesa.model.*;
import javax.swing.*;
import java.awt.*;

public class JanelaPrincipal extends JFrame {

    private final GameController controller;

    private PainelTabuleiro painelTabuleiro;
    private PainelControle painelControle;

    private Jogador j1;
    private Jogador j2;

    private enum Fase { POSICIONANDO_J1, POSICIONANDO_J2, TIRO_J1, TIRO_J2 }
    private Fase faseAtual;
    private final NivelDificuldade nivel;

    public JanelaPrincipal(String nomeJogador1, String nomeJogador2, NivelDificuldade nivel) {
        super("Batalha Naval");
        this.nivel = nivel;
        controller = new GameController();

        inicializarJogadores(nomeJogador1, nomeJogador2, nivel);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void inicializarJogadores(String nome1, String nome2, NivelDificuldade nivel) {
        int[] tamanho = tamanhoPorNivel(nivel);
        j1 = new Jogador(nome1, new Tabuleiro(tamanho[0], tamanho[1]));
        j2 = new Jogador(nome2, new Tabuleiro(tamanho[0], tamanho[1]));

        controller.iniciarJogo(j1, j2, nivel);
        controller.criarNaviosParaJogador(j1, nivel);
        controller.criarNaviosParaJogador(j2, nivel);

        faseAtual = Fase.POSICIONANDO_J1;
        carregarFase();
    }

    private void carregarFase() {
        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout(6,6));

        if (faseAtual == Fase.POSICIONANDO_J1) {
            montarPosicionamento(j1, "Posicionamento - " + j1.getNome(),
                    "Pronto — Próximo: Jogador 2", () -> {
                        JOptionPane.showMessageDialog(this,
                                "Passe o computador para " + j2.getNome() + ". Clique OK para continuar.");
                        faseAtual = Fase.POSICIONANDO_J2;
                        carregarFase();
                    });
        } else if (faseAtual == Fase.POSICIONANDO_J2) {
            montarPosicionamento(j2, "Posicionamento - " + j2.getNome(),
                    "Pronto — Iniciar Batalha", () -> {
                        JOptionPane.showMessageDialog(this,
                                "Posicionamento concluído. Passe o computador para " + j1.getNome() + " para iniciar a batalha.");
                        faseAtual = Fase.TIRO_J1;
                        carregarFase();
                    });
        } else { // fases de tiro
            Jogador atirador = (faseAtual == Fase.TIRO_J1) ? j1 : j2;
            Jogador alvo = (faseAtual == Fase.TIRO_J1) ? j2 : j1;

            painelTabuleiro = new PainelTabuleiro(controller, alvo);
            painelTabuleiro.setOcultarNavios(true);
            painelTabuleiro.setFaseAtual(PainelTabuleiro.FaseJogo.ATIRANDO);

            painelControle = new PainelControle(controller, atirador, painelTabuleiro);

            painelTabuleiro.setOnTiroEfetuadoListener(() -> {
                boolean fim = controller.getJogador1().perdeu() || controller.getJogador2().perdeu();
                if (fim) {
                    String vencedor = controller.getJogador1().perdeu() ? controller.getJogador2().getNome() : controller.getJogador1().getNome();
                    JOptionPane.showMessageDialog(this, vencedor + " venceu a partida!");
                    new TelaInicial().setVisible(true);
                    dispose();
                } else {
                    faseAtual = (faseAtual == Fase.TIRO_J1) ? Fase.TIRO_J2 : Fase.TIRO_J1;
                    JOptionPane.showMessageDialog(this,
                            "Passe o computador para " + ((faseAtual == Fase.TIRO_J1) ? j1.getNome() : j2.getNome()) + ". Clique OK para continuar.");
                    carregarFase();
                }
            });

            JPanel mainPanel = new JPanel(new BorderLayout(10,10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
            mainPanel.add(new JScrollPane(painelTabuleiro), BorderLayout.CENTER);

            JScrollPane sc = new JScrollPane(painelControle);
            sc.setPreferredSize(new Dimension(320, 0));
            mainPanel.add(sc, BorderLayout.EAST);

            getContentPane().add(createHeaderPanel("Batalha - " + atirador.getNome() + " atira"), BorderLayout.NORTH);
            getContentPane().add(mainPanel, BorderLayout.CENTER);
        }

        revalidate();
        repaint();
        setSize(1200, 800);
    }

    private void montarPosicionamento(Jogador jogador, String titulo, String textoBotao, Runnable acaoBotao) {
        painelTabuleiro = new PainelTabuleiro(controller, jogador);
        painelTabuleiro.setOcultarNavios(false);
        painelTabuleiro.setFaseAtual(PainelTabuleiro.FaseJogo.POSICIONANDO);

        painelControle = new PainelControle(controller, jogador, painelTabuleiro);

        JButton btnProximo = new JButton(textoBotao);
        btnProximo.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnProximo.addActionListener(e -> acaoBotao.run());

        JPanel mainPanel = new JPanel(new BorderLayout(10,10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        mainPanel.add(new JScrollPane(painelTabuleiro), BorderLayout.CENTER);

        JScrollPane sc = new JScrollPane(painelControle);
        sc.setPreferredSize(new Dimension(320, 0));
        mainPanel.add(sc, BorderLayout.EAST);

        getContentPane().add(createHeaderPanel(titulo), BorderLayout.NORTH);
        getContentPane().add(mainPanel, BorderLayout.CENTER);
        getContentPane().add(btnProximo, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel(String texto) {
        JPanel p = new JPanel(new BorderLayout());
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 18));
        p.add(l, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        return p;
    }

    private int[] tamanhoPorNivel(NivelDificuldade nivel) {
        switch (nivel) {
            case FACIL:
                return new int[]{10, 10};
            case MEDIO:
                return new int[]{15, 15};
            case DIFICIL:
                return new int[]{30, 30};
            default:
                return new int[]{10, 10};
        }
    }
}