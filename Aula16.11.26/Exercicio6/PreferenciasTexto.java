import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class PreferenciasTexto {
    public static void main(String[] args) {
        JFrame janela = new JFrame("Preferencia de Texto");
        janela.setSize(450, 200);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new BorderLayout());

        JLabel texto = new JLabel("Oi mundao!", JLabel.CENTER);
        texto.setFont(new Font("Arial", Font.PLAIN, 18));

        JCheckBox negrito = new JCheckBox("Negrito");
        JCheckBox italico = new JCheckBox("Italico");

        JRadioButton pequeno = new JRadioButton("Pequeno");
        JRadioButton medio = new JRadioButton("Médio");
        JRadioButton grande = new JRadioButton("Grande");
        medio.setSelected(true);

        // o ButtonGroup faz so um radio ficar marcado por vez
        ButtonGroup grupoTamanho = new ButtonGroup();
        grupoTamanho.add(pequeno);
        grupoTamanho.add(medio);
        grupoTamanho.add(grande);

        // uma acao so que todos os controles usam
        ActionListener mudarFonte = e -> {
            int estilo = Font.PLAIN;
            if (negrito.isSelected()) {
                estilo = estilo + Font.BOLD;
            }
            if (italico.isSelected()) {
                estilo = estilo + Font.ITALIC;
            }

            int tamanho = 18;
            if (pequeno.isSelected()) {
                tamanho = 12;
            } else if (medio.isSelected()) {
                tamanho = 18;
            } else if (grande.isSelected()) {
                tamanho = 28;
            }

            texto.setFont(new Font("Arial", estilo, tamanho));
        };

        negrito.addActionListener(mudarFonte);
        italico.addActionListener(mudarFonte);
        pequeno.addActionListener(mudarFonte);
        medio.addActionListener(mudarFonte);
        grande.addActionListener(mudarFonte);

        JPanel painelControles = new JPanel();
        painelControles.setLayout(new FlowLayout());
        painelControles.add(negrito);
        painelControles.add(italico);
        painelControles.add(pequeno);
        painelControles.add(medio);
        painelControles.add(grande);

        janela.add(texto, BorderLayout.CENTER);
        janela.add(painelControles, BorderLayout.SOUTH);

        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
