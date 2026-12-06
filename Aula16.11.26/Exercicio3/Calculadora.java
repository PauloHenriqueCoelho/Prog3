import javax.swing.*;
import java.awt.*;

public class Calculadora {
    public static void main(String[] args) {
        JFrame janela = new JFrame("Calculadora");
        janela.setSize(350, 250);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new GridLayout(5, 2));

        JTextField campo1 = new JTextField();
        JTextField campo2 = new JTextField();

        String[] operacoes = {"Somar", "Subtrair", "Multiplicar", "Dividir"};
        JComboBox<String> comboOperacao = new JComboBox<>(operacoes);

        JCheckBox mostrarNoPopup = new JCheckBox("Mostrar em JOptionPane");
        JButton botaoCalcular = new JButton("Calcular");
        JLabel labelResultado = new JLabel("Resultado: ");

        botaoCalcular.addActionListener(e -> {
            double n1;
            double n2;

            // se a pessoa digitar letra, o parseDouble da erro
            try {
                n1 = Double.parseDouble(campo1.getText());
                n2 = Double.parseDouble(campo2.getText());
            } catch (NumberFormatException erro) {
                JOptionPane.showMessageDialog(janela, "Digite apenas numeros seu jumento");
                return;
            }

            String operacao = (String) comboOperacao.getSelectedItem();
            double resultado = 0;

            if (operacao.equals("Somar")) {
                resultado = n1 + n2;
            } else if (operacao.equals("Subtrair")) {
                resultado = n1 - n2;
            } else if (operacao.equals("Multiplicar")) {
                resultado = n1 * n2;
            } else if (operacao.equals("Dividir")) {
                if (n2 == 0) {
                    JOptionPane.showMessageDialog(janela, "Impossivel dividir por zero");
                    return;
                }
                resultado = n1 / n2;
            }

            if (mostrarNoPopup.isSelected()) {
                JOptionPane.showMessageDialog(janela, "Resultado: " + resultado);
            } else {
                labelResultado.setText("Resultado: " + resultado);
            }
        });

        janela.add(new JLabel("Numero 1:"));
        janela.add(campo1);
        janela.add(new JLabel("Numero 2:"));
        janela.add(campo2);
        janela.add(new JLabel("Operacao:"));
        janela.add(comboOperacao);
        janela.add(mostrarNoPopup);
        janela.add(botaoCalcular);
        janela.add(labelResultado);

        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
