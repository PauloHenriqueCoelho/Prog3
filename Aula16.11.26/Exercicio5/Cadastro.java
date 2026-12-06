import javax.swing.*;
import java.awt.*;

public class Cadastro {
    public static void main(String[] args) {
        JFrame janela = new JFrame("Cadastro");
        janela.setSize(350, 180);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new BorderLayout());

        // painel de cima com os campos (GridLayout)
        JPanel painelCampos = new JPanel();
        painelCampos.setLayout(new GridLayout(3, 2));

        JTextField campoNome = new JTextField();
        JTextField campoEmail = new JTextField();
        JTextField campoTelefone = new JTextField();

        painelCampos.add(new JLabel("Nome:"));
        painelCampos.add(campoNome);
        painelCampos.add(new JLabel("email:"));
        painelCampos.add(campoEmail);
        painelCampos.add(new JLabel("Telefone:"));
        painelCampos.add(campoTelefone);

        // painel de baixo com os botoes (FlowLayout)
        JPanel painelBotoes = new JPanel();
        painelBotoes.setLayout(new FlowLayout());

        JButton botaoSalvar = new JButton("Salvar");
        JButton botaoLimpar = new JButton("Limpar");

        botaoSalvar.addActionListener(e -> {
            String nome = campoNome.getText();
            String email = campoEmail.getText();
            String telefone = campoTelefone.getText();

            JOptionPane.showMessageDialog(janela,
                    "Nome: " + nome + "\nE-mail: " + email + "\nTelefone: " + telefone);
        });

        botaoLimpar.addActionListener(e -> {
            campoNome.setText("");
            campoEmail.setText("");
            campoTelefone.setText("");
        });

        painelBotoes.add(botaoSalvar);
        painelBotoes.add(botaoLimpar);

        janela.add(painelCampos, BorderLayout.CENTER);
        janela.add(painelBotoes, BorderLayout.SOUTH);

        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
