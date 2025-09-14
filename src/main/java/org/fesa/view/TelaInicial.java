package org.fesa.view;

import org.fesa.controller.GameController.*;
import org.fesa.model.*;
import javax.swing.*;
import java.awt.*;

public class TelaInicial extends JFrame {

    private JTextField txtJogador1;
    private JTextField txtJogador2;
    private JComboBox<NivelDificuldade> comboNivel;

    public TelaInicial() {
        super("Batalha Naval - Início");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 300);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("Batalha Naval", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        panel.add(new JLabel("Nome Jogador 1:"), gbc);
        gbc.gridx = 1;
        txtJogador1 = new JTextField(15);
        panel.add(txtJogador1, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Nome Jogador 2:"), gbc);
        gbc.gridx = 1;
        txtJogador2 = new JTextField(15);
        panel.add(txtJogador2, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panel.add(new JLabel("Nível:"), gbc);
        gbc.gridx = 1;
        comboNivel = new JComboBox<>(NivelDificuldade.values());
        panel.add(comboNivel, gbc);

        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        JButton btnIniciar = new JButton("Iniciar Jogo");
        btnIniciar.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnIniciar.addActionListener(e -> iniciarJogo());
        panel.add(btnIniciar, gbc);

        add(panel);
    }

    private void iniciarJogo() {
        String nome1 = txtJogador1.getText().trim();
        String nome2 = txtJogador2.getText().trim();
        NivelDificuldade nivel = (NivelDificuldade) comboNivel.getSelectedItem();
        if (nome1.isEmpty() || nome2.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha os nomes dos jogadores.");
            return;
        }
        new JanelaPrincipal(nome1, nome2, nivel).setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaInicial().setVisible(true));
    }
}