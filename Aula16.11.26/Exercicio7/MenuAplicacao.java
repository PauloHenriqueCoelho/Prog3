import javax.swing.*;
import java.awt.*;

public class MenuAplicacao {
    public static void main(String[] args) {
        JFrame janela = new JFrame("Menu de Aplicacao");
        janela.setSize(400, 200);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLayout(new FlowLayout());

        JTextField campoEscolha = new JTextField(25);
        campoEscolha.setEditable(false);

        JMenuBar barraMenu = new JMenuBar();

        // menu Arquivo
        JMenu menuArquivo = new JMenu("Arquivo");
        JMenuItem itemNovo = new JMenuItem("Novo");

        JMenu subMenuAbrir = new JMenu("Abrir");
        JMenuItem itemTexto = new JMenuItem("Arquivo de texto");
        JMenuItem itemImagem = new JMenuItem("Imagem");
        subMenuAbrir.add(itemTexto);
        subMenuAbrir.add(itemImagem);

        JMenuItem itemSair = new JMenuItem("Sair");

        menuArquivo.add(itemNovo);
        menuArquivo.add(subMenuAbrir);
        menuArquivo.addSeparator();
        menuArquivo.add(itemSair);

        // menu Ajuda
        JMenu menuAjuda = new JMenu("Ajuda");
        JMenuItem itemSobre = new JMenuItem("Sobre");
        menuAjuda.add(itemSobre);

        barraMenu.add(menuArquivo);
        barraMenu.add(menuAjuda);

        itemNovo.addActionListener(e -> {
            campoEscolha.setText("Voce escolheu: Novo");
        });

        itemTexto.addActionListener(e -> {
            campoEscolha.setText("Voce escolheu: Abrir > Arquivo de texto");
        });

        itemImagem.addActionListener(e -> {
            campoEscolha.setText("Voce escolheu: Abrir > Imagem");
        });

        itemSobre.addActionListener(e -> {
            campoEscolha.setText("Voce escolheu: Sobre");
        });

        itemSair.addActionListener(e -> {
            campoEscolha.setText("Voce escolheu: Sair");

            int resposta = JOptionPane.showConfirmDialog(janela,
                    "Deseja mesmo sair?", "Sair", JOptionPane.YES_NO_OPTION);

            if (resposta == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        janela.setJMenuBar(barraMenu);
        janela.add(new JLabel("iten escolhido:"));
        janela.add(campoEscolha);

        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
    }
}
