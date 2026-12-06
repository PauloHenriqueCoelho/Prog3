import javax.swing.*;
import java.awt.*;

public class Login {
    public static void main(String[] args) {
        JFrame janela = new JFrame("Login");
        janela.setSize(300, 150);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new GridLayout(3, 2));

        JLabel labelUsuario = new JLabel("Usuario:");
        JTextField campoUsuario = new JTextField();

        JLabel labelSenha = new JLabel("Senha:");
        JPasswordField campoSenha = new JPasswordField();

        JButton botaoEntrar = new JButton("Entrar");

        botaoEntrar.addActionListener(e -> {
            String usuario = campoUsuario.getText();

            if (usuario.equals("")) {
                JOptionPane.showMessageDialog(janela, "Digite o nome de usuario");
            } else if (campoSenha.getPassword().length == 0) {
                JOptionPane.showMessageDialog(janela, "Digite a senha");
            } else {
                JOptionPane.showMessageDialog(janela, "Bem vindo, " + usuario + "!");
            }
        });

        janela.add(labelUsuario);
        janela.add(campoUsuario);
        janela.add(labelSenha);
        janela.add(campoSenha);
        janela.add(new JLabel(""));
        janela.add(botaoEntrar);

        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
