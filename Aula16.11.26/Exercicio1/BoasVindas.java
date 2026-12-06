import javax.swing.*;
import java.awt.*;

public class BoasVindas {
    public static void main(String[] args) {
        JFrame janela = new JFrame("Minha janela");
        janela.setSize(300, 150);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new FlowLayout());

        JLabel mensagem = new JLabel("Seja bem vindo ao meu programa");
        JButton botaoFechar = new JButton("Fechar");

        // quando clicar no botao, fecha a janela
        botaoFechar.addActionListener(e -> {
            janela.dispose();
        });

        janela.add(mensagem);
        janela.add(botaoFechar);

        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
