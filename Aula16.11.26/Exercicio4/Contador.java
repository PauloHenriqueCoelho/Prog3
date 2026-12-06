import javax.swing.*;
import java.awt.*;

public class Contador {

    // fica fora do main porque o valor muda dentro dos botoes
    static int valor = 0;

    public static void main(String[] args) {
        JFrame janela = new JFrame("Contador");
        janela.setSize(300, 120);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new FlowLayout());

        JLabel labelValor = new JLabel("Valor: 0");
        JButton botaoMais = new JButton("+1");
        JButton botaoMenos = new JButton("-1");
        JButton botaoZerar = new JButton("Zerar");

        // comeca em 0, entao o -1 comeca desabilitado
        botaoMenos.setEnabled(false);

        botaoMais.addActionListener(e -> {
            valor = valor + 1;
            labelValor.setText("Valor: " + valor);
            botaoMenos.setEnabled(true);
        });

        botaoMenos.addActionListener(e -> {
            valor = valor - 1;
            labelValor.setText("Valor: " + valor);
            if (valor == 0) {
                botaoMenos.setEnabled(false);
            }
        });

        botaoZerar.addActionListener(e -> {
            valor = 0;
            labelValor.setText("Valor: " + valor);
            botaoMenos.setEnabled(false);
        });

        janela.add(labelValor);
        janela.add(botaoMais);
        janela.add(botaoMenos);
        janela.add(botaoZerar);

        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
