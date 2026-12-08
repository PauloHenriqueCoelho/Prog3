import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// Parte visual do sistema (Swing), Nao tem regra de negocio aqui,
// quando precisa de alguma coisa ela pede pra Locadora
public class Tela extends JFrame {

    // pega a unica Locadora (Singleton)
    private final Locadora locadora = Locadora.getInstancia();
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // componentes que ficam como atributo porque o atualizar() precisa mexer neles depois

    // Filmes
    private final DefaultTableModel tabelaFilmes = new DefaultTableModel(
            new String[]{"Título", "Genero", "Ano", "Duracao", "Classif.", "Categoria", "Disponíveis"}, 0);
    private final JTextField txtBusca = new JTextField(10);
    private final JTextField txtFiltroGenero = new JTextField(8);
    private final JComboBox<String> cbFiltroCategoria =
            new JComboBox<>(new String[]{"Todas", "Lançamento", "Catalogo", "Classico", "Infantil"});
    private final JCheckBox chkDisponiveis = new JCheckBox("Só disponíveis");

    // Clientes
    private final DefaultTableModel tabelaClientes =
            new DefaultTableModel(new String[]{"Nome", "CPF", "Idade", "Plano"}, 0);

    // Locacao
    private final JComboBox<Cliente> cbCliente = new JComboBox<>();
    private final JComboBox<Filme> cbFilme = new JComboBox<>();
    private final DefaultListModel<Filme> carrinho = new DefaultListModel<>();

    // Devolucao
    private final DefaultListModel<ItemLocacao> pendentes = new DefaultListModel<>();
    private final JList<ItemLocacao> listaPendentes = new JList<>(pendentes);

    // Relatorios
    private final JTextArea txtRelatorio = new JTextArea();
    private final JComboBox<Cliente> cbClienteRelatorio = new JComboBox<>();

    // monta a janela com as 5 abas
    public Tela() {
        super("Locadora de Filmes");
        JTabbedPane abas = new JTabbedPane();
        abas.add("Filmes", abaFilmes());
        abas.add("Clientes", abaClientes());
        abas.add("Locacao", abaLocacao());
        abas.add("Devolucao", abaDevolucao());
        abas.add("Relatorios", abaRelatorios());
        // toda vez que troca de aba, recarrega as listas pra nao ficar desatualizado
        abas.addChangeListener(e -> atualizar());
        add(abas);
        atualizar();
        setSize(900, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    // ---------------- Aba Filmes ----------------
    // parte de cima: formulario de cadastro e filtros, embaixo: tabela com os filmes

    private JPanel abaFilmes() {
        JTextField titulo = new JTextField(12), genero = new JTextField(8), ano = new JTextField(4),
                duracao = new JTextField(4), copias = new JTextField(3);
        JComboBox<Integer> classificacao = new JComboBox<>(new Integer[]{0, 10, 12, 14, 16, 18});
        JComboBox<String> categoria = new JComboBox<>(new String[]{"Lancamento", "Catalogo", "Classico", "Infantil"});
        JButton cadastrar = new JButton("Cadastrar");

        JPanel form = new JPanel();
        form.add(new JLabel("Titulo")); form.add(titulo);
        form.add(new JLabel("Ganero")); form.add(genero);
        form.add(new JLabel("Ano")); form.add(ano);
        form.add(new JLabel("Duracao")); form.add(duracao);
        form.add(new JLabel("Classif.")); form.add(classificacao);
        form.add(categoria);
        form.add(new JLabel("Copias")); form.add(copias);
        form.add(cadastrar);

        // botao cadastrar: valida os campos, descobre qual categoria foi escolhida,
        // cria o objeto certo e manda a Locadora guardar
        cadastrar.addActionListener(e -> {
            try {
                if (titulo.getText().trim().isEmpty() || genero.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Preencha titulo e genero.");
                }
                // se nao for numero, cai no NumberFormatException la embaixo
                int a = Integer.parseInt(ano.getText().trim());
                int d = Integer.parseInt(duracao.getText().trim());
                int c = Integer.parseInt(copias.getText().trim());
                if (c <= 0 || d <= 0) throw new IllegalArgumentException("Duracao e copias devem ser maiores que zero.");
                int cl = (Integer) classificacao.getSelectedItem();
                String t = titulo.getText().trim(), g = genero.getText().trim();
                Filme f;
                // aqui escolhe a classe filha de acordo com a categoria selecionada
                // (a posicao do case e a mesma posicao do item no combo)
                switch (categoria.getSelectedIndex()) {
                    case 0: f = new FilmeLancamento(t, g, a, d, cl, c); break;
                    case 1: f = new FilmeCatalogo(t, g, a, d, cl, c); break;
                    case 2: f = new FilmeClassico(t, g, a, d, cl, c); break;
                    default: f = new FilmeInfantil(t, g, a, d, cl, c);
                }
                locadora.cadastrarFilme(f);
                JOptionPane.showMessageDialog(this, "Filme cadastrado!");
                atualizar();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ano, duracao e copias precisam ser numeros.");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        // filtros da tabela (o filtro em si roda no atualizar() que chama a Locadora)
        JPanel filtros = new JPanel();
        JButton filtrar = new JButton("Filtrar");
        filtrar.addActionListener(e -> atualizar());
        filtros.add(new JLabel("Buscar titulo")); filtros.add(txtBusca);
        filtros.add(new JLabel("Genero")); filtros.add(txtFiltroGenero);
        filtros.add(new JLabel("Categoria")); filtros.add(cbFiltroCategoria);
        filtros.add(chkDisponiveis);
        filtros.add(filtrar);

        JPanel topo = new JPanel(new GridLayout(2, 1));
        topo.add(form);
        topo.add(filtros);

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(new JTable(tabelaFilmes)), BorderLayout.CENTER);
        return painel;
    }

    // ---------------- Aba Clientes ----------------

    private JPanel abaClientes() {
        JTextField nome = new JTextField(14), cpf = new JTextField(11), nascimento = new JTextField(8);
        JComboBox<Plano> plano = new JComboBox<>(Plano.values());
        JButton cadastrar = new JButton("Cadastrar");

        JPanel form = new JPanel();
        form.add(new JLabel("Nome")); form.add(nome);
        form.add(new JLabel("CPF")); form.add(cpf);
        form.add(new JLabel("Nascimento (dd/mm/aaaa)")); form.add(nascimento);
        form.add(new JLabel("Plano")); form.add(plano);
        form.add(cadastrar);

        // validacoes em ordem: nome, CPF, data, so cadastra se passar nas tres
        cadastrar.addActionListener(e -> {
            if (nome.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o nome.");
            } else if (!Cliente.cpfValido(cpf.getText())) {
                JOptionPane.showMessageDialog(this, "CPF inalido!");
            } else {
                try {
                    // se a data estiver num formato errado o parse da excecao e cai no catch
                    LocalDate data = LocalDate.parse(nascimento.getText().trim(), formato);
                    locadora.cadastrarCliente(new Cliente(nome.getText().trim(), cpf.getText().replaceAll("\\D", ""),
                            data, (Plano) plano.getSelectedItem()));
                    JOptionPane.showMessageDialog(this, "Cliente cadastrado!");
                    atualizar();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Data invalida. Use dd/mm/aaaa.");
                }
            }
        });

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(form, BorderLayout.NORTH);
        painel.add(new JScrollPane(new JTable(tabelaClientes)), BorderLayout.CENTER);
        return painel;
    }

    // ---------------- Aba Locacao (carrinho) ----------------
    // escolhe o cliente, vai adicionando filmes no carrinho e depois finaliza

    private JPanel abaLocacao() {
        JButton adicionar = new JButton("Adicionar ao carrinho");
        JButton remover = new JButton("Remover");
        JButton finalizar = new JButton("Finalizar locacao");
        JList<Filme> listaCarrinho = new JList<>(carrinho);

        // antes de colocar no carrinho ja valida (atraso, idade e estoque)
        // se der erro, a mensagem da excecao aparece na tela
        adicionar.addActionListener(e -> {
            Cliente c = (Cliente) cbCliente.getSelectedItem();
            Filme f = (Filme) cbFilme.getSelectedItem();
            if (c == null || f == null) return;
            try {
                locadora.validar(c, f);
                carrinho.addElement(f);
            } catch (ClienteBloqueadoException | ClassificacaoIndevidaException | FilmeIndisponivelException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        remover.addActionListener(e -> {
            if (listaCarrinho.getSelectedIndex() >= 0) carrinho.remove(listaCarrinho.getSelectedIndex());
        });
        finalizar.addActionListener(e -> finalizarLocacao());

        JPanel topo = new JPanel();
        topo.add(new JLabel("Cliente")); topo.add(cbCliente);
        topo.add(new JLabel("Filme")); topo.add(cbFilme);
        topo.add(adicionar);

        JPanel baixo = new JPanel();
        baixo.add(remover);
        baixo.add(finalizar);

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(listaCarrinho), BorderLayout.CENTER);
        painel.add(baixo, BorderLayout.SOUTH);
        return painel;
    }

    // fluxo principal do sistema: carrinho vira locacao
    // 1) revalida tudo  2) mostra resumo pra confirmar  3) confirma, gera comprovante e limpa o carrinho
    private void finalizarLocacao() {
        Cliente c = (Cliente) cbCliente.getSelectedItem();
        if (c == null || carrinho.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escolha o cliente e adicione filmes.");
            return;
        }
        // passa o conteudo do carrinho (modelo da tela) pra uma lista normal
        List<Filme> filmes = new ArrayList<>();
        for (int i = 0; i < carrinho.size(); i++) filmes.add(carrinho.get(i));
        for (Filme f : filmes) {
            try {
                locadora.validar(c, f); // revalida, caso o cliente tenha sido trocado
            } catch (ClienteBloqueadoException | ClassificacaoIndevidaException | FilmeIndisponivelException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
                return;
            }
            // se o mesmo filme esta 2x no carrinho, precisa ter pelo menos 2 copias
            if (filmes.stream().filter(x -> x == f).count() > f.getDisponiveis()) {
                JOptionPane.showMessageDialog(this, "Nao tem copias suficientes de " + f.getTitulo());
                return;
            }
        }
        // cria a locacao mas ainda nao confirma, so pra mostrar o resumo com os valores
        Locacao l = locadora.criarLocacao(c, filmes);
        String resumo = l.resumo();
        int ok = JOptionPane.showConfirmDialog(this, new JTextArea(resumo), "Confirmar locação?", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            // so aqui o estoque diminui e tudo e salvo
            locadora.confirmar(l);
            locadora.gerarComprovante("comprovante_locacao_" + l.getNumero() + ".txt", resumo);
            JOptionPane.showMessageDialog(this, new JTextArea("COMPROVANTE DE LOCAÇÃO\n\n" + resumo));
            carrinho.clear();
            atualizar();
        }
    }

    // ---------------- Aba Devolucao ----------------
    // lista os itens pendentes, seleciona um, informa a data e devolve

    private JPanel abaDevolucao() {
        JTextField data = new JTextField(LocalDate.now().format(formato), 8);
        JButton devolver = new JButton("Devolver filme selecionado");
        devolver.addActionListener(e -> {
            ItemLocacao item = listaPendentes.getSelectedValue();
            if (item == null) return;
            try {
                LocalDate d = LocalDate.parse(data.getText().trim(), formato);
                // o item calcula a multa e devolve a copia pro estoque
                locadora.devolver(item, d);
                String texto = String.format("COMPROVANTE DE DEVOLUÇÃO%n%nCliente: %s%nFilme: %s%nDevolvido em: %s"
                                + "%nDias de atraso: %d%nMulta: R$ %.2f%n", item.getLocacao().getCliente(),
                        item.getFilme().getTitulo(), d, item.diasAtraso(d), item.getMulta());
                locadora.gerarComprovante("comprovante_devolucao_" + System.currentTimeMillis() + ".txt", texto);
                JOptionPane.showMessageDialog(this, new JTextArea(texto));
                atualizar();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Data inválida. Use dd/mm/aaaa.");
            }
        });

        JPanel topo = new JPanel();
        topo.add(new JLabel("Data da devolução")); topo.add(data);
        topo.add(devolver);

        JPanel painel = new JPanel(new BorderLayout());
        painel.add(topo, BorderLayout.NORTH);
        painel.add(new JScrollPane(listaPendentes), BorderLayout.CENTER);
        return painel;
    }

    // ---------------- Aba Relatorios ----------------
    // cada botao pede um relatorio (texto pronto) pra Locadora e joga na area de texto

    private JPanel abaRelatorios() {
        JButton maisAlugados = new JButton("Mais alugados");
        JButton atrasos = new JButton("Em atraso");
        JButton historico = new JButton("Histórico do cliente");
        JButton faturamento = new JButton("Faturamento");
        // por padrao o periodo vai do dia 1 do mes ate hoje
        JTextField inicio = new JTextField(LocalDate.now().withDayOfMonth(1).format(formato), 8);
        JTextField fim = new JTextField(LocalDate.now().format(formato), 8);

        maisAlugados.addActionListener(e -> txtRelatorio.setText(locadora.relatorioMaisAlugados()));
        atrasos.addActionListener(e -> txtRelatorio.setText(locadora.relatorioAtrasos()));
        historico.addActionListener(e -> {
            Cliente c = (Cliente) cbClienteRelatorio.getSelectedItem();
            if (c != null) txtRelatorio.setText(locadora.relatorioHistorico(c));
        });
        faturamento.addActionListener(e -> {
            try {
                txtRelatorio.setText(locadora.relatorioFaturamento(LocalDate.parse(inicio.getText().trim(), formato),
                        LocalDate.parse(fim.getText().trim(), formato)));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Datas inválidas. Use dd/mm/aaaa.");
            }
        });

        JPanel botoes = new JPanel();
        botoes.add(maisAlugados);
        botoes.add(atrasos);
        botoes.add(cbClienteRelatorio); botoes.add(historico);
        botoes.add(inicio); botoes.add(new JLabel("a")); botoes.add(fim); botoes.add(faturamento);

        txtRelatorio.setEditable(false);
        JPanel painel = new JPanel(new BorderLayout());
        painel.add(botoes, BorderLayout.NORTH);
        painel.add(new JScrollPane(txtRelatorio), BorderLayout.CENTER);
        return painel;
    }

    // ---------------- Atualizacao das listas ----------------
    // recarrega tudo que aparece na tela a partir dos dados da Locadora
    // e chamado depois de qualquer mudanca e quando troca de aba

    private void atualizar() {
        // tabela de filmes (ja aplicando os filtros da aba Filmes)
        tabelaFilmes.setRowCount(0);
        for (Filme f : locadora.buscar(txtBusca.getText().trim(), txtFiltroGenero.getText().trim(),
                (String) cbFiltroCategoria.getSelectedItem(), chkDisponiveis.isSelected())) {
            tabelaFilmes.addRow(new Object[]{f.getTitulo(), f.getGenero(), f.getAno(), f.getDuracao() + " min",
                    f.getClassificacao() == 0 ? "L" : f.getClassificacao(), f.getCategoria(),
                    f.getDisponiveis() + "/" + f.getCopias()});
        }

        // tabela de clientes
        tabelaClientes.setRowCount(0);
        for (Cliente c : locadora.getClientes()) {
            tabelaClientes.addRow(new Object[]{c.getNome(), c.getCpf(), c.getIdade(), c.getPlano()});
        }

        // combos da aba Locacao e Relatorios, guarda o cliente que estava selecionado
        // pra nao voltar pro primeiro da lista toda vez que atualiza
        Object clienteSelecionado = cbCliente.getSelectedItem();
        cbCliente.setModel(new DefaultComboBoxModel<>(locadora.getClientes().toArray(new Cliente[0])));
        if (clienteSelecionado != null) cbCliente.setSelectedItem(clienteSelecionado);
        cbClienteRelatorio.setModel(new DefaultComboBoxModel<>(locadora.getClientes().toArray(new Cliente[0])));
        cbFilme.setModel(new DefaultComboBoxModel<>(locadora.getFilmes().toArray(new Filme[0])));

        // lista de itens pendentes da aba Devolucao
        pendentes.clear();
        for (ItemLocacao i : locadora.itensPendentes()) pendentes.addElement(i);
    }

    // comeca o programa, o invokeLater e o jeito certo de abrir janela no Swing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Tela().setVisible(true));
    }
}

// ======================================================================

// contrato: toda classe que implementar isso e obrigada a ter esses 3 metodos
// o Filme implementa, entao todas as categorias precisam responder isso
interface Calculavel {
    double calcularValorLocacao();
    double calcularMulta(long diasAtraso);
    int getPrazo();
}

// ======================================================================

// os 3 planos de cliente e o desconto de cada um (0.10 = 10%)
enum Plano {
    COMUM(0.0), ESTUDANTE(0.10), PREMIUM(0.20);

    private final double desconto;

    Plano(double desconto) { this.desconto = desconto; }

    public double getDesconto() { return desconto; }
}

// ======================================================================

// classe base de todo filme, abstrata porque nao existe "filme generico", sempre e de uma categoria
// guarda o que e igual pra todos, o que muda (preco, prazo, multa) fica nas filhas
abstract class Filme implements Calculavel, Serializable {
    protected String titulo, genero;
    protected int ano, duracao, classificacao, copias, disponiveis;

    public Filme(String titulo, String genero, int ano, int duracao, int classificacao, int copias) {
        this.titulo = titulo;
        this.genero = genero;
        this.ano = ano;
        this.duracao = duracao;
        this.classificacao = classificacao;
        this.copias = copias;
        this.disponiveis = copias; // comeca com todas as copias disponiveis
    }

    // cada filha diz qual e a sua categoria
    public abstract String getCategoria();

    public String getTitulo() { return titulo; }
    public String getGenero() { return genero; }
    public int getAno() { return ano; }
    public int getDuracao() { return duracao; }
    public int getClassificacao() { return classificacao; }
    public int getCopias() { return copias; }
    public int getDisponiveis() { return disponiveis; }
    public void setDisponiveis(int d) { disponiveis = d; }

    // e o que aparece nos combos e listas da tela
    @Override
    public String toString() { return titulo + " (" + getCategoria() + ")"; }
}

// ======================================================================

// as 4 categorias abaixo herdam de Filme e so mudam prazo, preco por dia e multa por dia
// se quiser adicionar um novo tipo de FILME comeca por aq né

// prazo 2 dias, 10 por dia, multa 5 por dia de atraso
class FilmeLancamento extends Filme {
    public FilmeLancamento(String titulo, String genero, int ano, int duracao, int classificacao, int copias) {
        super(titulo, genero, ano, duracao, classificacao, copias);
    }

    public String getCategoria() { return "Lançamento"; }
    public int getPrazo() { return 2; }
    public double calcularValorLocacao() { return 10.0 * getPrazo(); }
    public double calcularMulta(long diasAtraso) { return diasAtraso > 0 ? 5.0 * diasAtraso : 0; }
}

// ======================================================================

// prazo 3 dias, 6 por dia, multa 2,50 por dia de atraso
class FilmeCatalogo extends Filme {
    public FilmeCatalogo(String titulo, String genero, int ano, int duracao, int classificacao, int copias) {
        super(titulo, genero, ano, duracao, classificacao, copias);
    }

    public String getCategoria() { return "Catálogo"; }
    public int getPrazo() { return 3; }
    public double calcularValorLocacao() { return 6.0 * getPrazo(); }
    public double calcularMulta(long diasAtraso) { return diasAtraso > 0 ? 2.5 * diasAtraso : 0; }
}

// ======================================================================

// prazo 5 dias, 4 por dia, multa 2 por dia de atraso
class FilmeClassico extends Filme {
    public FilmeClassico(String titulo, String genero, int ano, int duracao, int classificacao, int copias) {
        super(titulo, genero, ano, duracao, classificacao, copias);
    }

    public String getCategoria() { return "Clássico"; }
    public int getPrazo() { return 5; }
    public double calcularValorLocacao() { return 4.0 * getPrazo(); }
    public double calcularMulta(long diasAtraso) { return diasAtraso > 0 ? 2.0 * diasAtraso : 0; }
}

// ======================================================================

// prazo 4 dias, 3 por dia, multa 1,50 por dia de atraso
class FilmeInfantil extends Filme {
    public FilmeInfantil(String titulo, String genero, int ano, int duracao, int classificacao, int copias) {
        super(titulo, genero, ano, duracao, classificacao, copias);
    }

    public String getCategoria() { return "Infantil"; }
    public int getPrazo() { return 4; }
    public double calcularValorLocacao() { return 3.0 * getPrazo(); }
    public double calcularMulta(long diasAtraso) { return diasAtraso > 0 ? 1.5 * diasAtraso : 0; }
}

// ======================================================================

// dados do cliente, a idade nao e guardada, e calculada pela data de nascimento
class Cliente implements Serializable {
    private String nome, cpf;
    private LocalDate nascimento;
    private Plano plano;

    public Cliente(String nome, String cpf, LocalDate nascimento, Plano plano) {
        this.nome = nome;
        this.cpf = cpf;
        this.nascimento = nascimento;
        this.plano = plano;
    }

    // calcula na hora, assim nunca fica desatualizada
    public int getIdade() { return Period.between(nascimento, LocalDate.now()).getYears(); }

    public String getNome() { return nome; } //pegar nome
    public String getCpf() { return cpf; } //peegar CPF
    public LocalDate getNascimento() { return nascimento; } //pegar nascimento
    public Plano getPlano() { return plano; } //pegar plano

    // validacao do CPF pelos dois digitos verificadores
    // static porque nao precisa de um cliente criado pra testar um CPF
    public static boolean cpfValido(String cpf) { // aqui verifica se o cpf e valido
        cpf = cpf.replaceAll("\\D", ""); // tira tudo que nao e numero (pontos e traco)
        // tem que ter 11 digitos e nao pode ser tudo igual (tipo 111.111.111-11)
        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) return false;
        // t = 9 confere o primeiro digito verificador, t = 10 confere o segundo
        for (int t = 9; t < 11; t++) {
            int soma = 0;
            for (int i = 0; i < t; i++) soma += (cpf.charAt(i) - '0') * (t + 1 - i);
            int digito = (soma * 10) % 11 % 10;
            if (cpf.charAt(t) - '0' != digito) return false;
        }
        return true;
    }

    @Override
    public String toString() { return nome; }
}

// ======================================================================

// um filme dentro de uma locacao, cada item tem a propria data de devolucao,
// o proprio valor e a propria multa (por isso da pra devolver um filme de cada vez)
class ItemLocacao implements Serializable {
    private Locacao locacao;
    private Filme filme;
    private LocalDate dataPrevista, dataDevolucao;
    private double valor, multa;

    public ItemLocacao(Locacao locacao, Filme filme) {
        this.locacao = locacao;
        this.filme = filme;
        this.valor = filme.calcularValorLocacao();
        // data prevista = dia da locacao + prazo da categoria do filme
        this.dataPrevista = locacao.getData().plusDays(filme.getPrazo());
    }

    // quantos dias passou do prazo (nunca fica negativo, no prazo e zero)
    public long diasAtraso(LocalDate data) {
        return Math.max(0, ChronoUnit.DAYS.between(dataPrevista, data));
    }

    // registra a devolucao: guarda a data, calcula a multa e a copia volta pro estoque
    public void devolver(LocalDate data) {
        dataDevolucao = data;
        multa = filme.calcularMulta(diasAtraso(data));
        filme.setDisponiveis(filme.getDisponiveis() + 1);
    }

    // sem data de devolucao significa que ainda nao devolveu
    public boolean isDevolvido() { return dataDevolucao != null; }
    // atrasado = ainda nao devolveu e hoje ja passou da data prevista
    public boolean isAtrasado() { return !isDevolvido() && LocalDate.now().isAfter(dataPrevista); }

    public Locacao getLocacao() { return locacao; }
    public Filme getFilme() { return filme; }
    public LocalDate getDataPrevista() { return dataPrevista; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public double getValor() { return valor; }
    public double getMulta() { return multa; }

    // e o texto que aparece na lista da aba Devolucao
    @Override
    public String toString() {
        return filme.getTitulo() + " - " + locacao.getCliente().getNome() + " - devolver até " + dataPrevista
                + (isAtrasado() ? " (ATRASADO)" : "");
    }
}

// ======================================================================

// a locacao inteira (o "pedido"): um cliente, uma data e varios itens
// o total ja e calculado na hora que cria
class Locacao implements Serializable {
    private int numero;
    private Cliente cliente;
    private LocalDate data;
    private List<ItemLocacao> itens = new ArrayList<>();
    private double subtotal, descontoPromocao, descontoPlano, total;

    // cada filme do carrinho vira um ItemLocacao
    public Locacao(int numero, Cliente cliente, LocalDate data, List<Filme> filmes) {
        this.numero = numero;
        this.cliente = cliente;
        this.data = data;
        for (Filme f : filmes) itens.add(new ItemLocacao(this, f));
        calcular();
    }

    // Promocao "leve 3 pague 2": a cada 3 filmes, o mais barato sai de graca
    // Depois aplica o desconto do plano do cliente
    private void calcular() {
        // soma de tudo sem desconto
        subtotal = itens.stream().mapToDouble(ItemLocacao::getValor).sum();
        // ordena do mais barato pro mais caro e pega os N primeiros (N = quantidade de filmes / 3)
        // ex: 7 filmes da 2 de graca, os 2 mais baratos
        descontoPromocao = itens.stream().mapToDouble(ItemLocacao::getValor).sorted()
                .limit(itens.size() / 3).sum();
        // o desconto do plano e em cima do valor que sobrou depois da promocao
        descontoPlano = (subtotal - descontoPromocao) * cliente.getPlano().getDesconto();
        total = subtotal - descontoPromocao - descontoPlano;
    }

    // texto do resumo, usado na confirmacao e no comprovante
    public String resumo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Locação nº ").append(numero).append(" - ").append(data).append("\n");
        sb.append("Cliente: ").append(cliente.getNome()).append(" (plano ").append(cliente.getPlano()).append(")\n\n");
        for (ItemLocacao i : itens) {
            sb.append(String.format("%-30s R$ %6.2f  devolver até %s%n", i.getFilme(), i.getValor(), i.getDataPrevista()));
        }
        sb.append(String.format("%nSubtotal:           R$ %.2f%n", subtotal));
        sb.append(String.format("Leve 3 pague 2:    -R$ %.2f%n", descontoPromocao));
        sb.append(String.format("Desconto do plano: -R$ %.2f%n", descontoPlano));
        sb.append(String.format("TOTAL:              R$ %.2f%n", total));
        return sb.toString();
    }

    public int getNumero() { return numero; }
    public Cliente getCliente() { return cliente; }
    public LocalDate getData() { return data; }
    public List<ItemLocacao> getItens() { return itens; }
    public double getTotal() { return total; }
}

// ======================================================================

// as 3 excecoes abaixo sao erros de regra de negocio, lancadas pelo validar() da Locadora
// a Tela pega elas e mostra a mensagem num JOptionPane

// nao tem copia disponivel do filme
class FilmeIndisponivelException extends Exception {
    public FilmeIndisponivelException(String mensagem) { super(mensagem); }
}

// ======================================================================

// cliente com filme atrasado
class ClienteBloqueadoException extends Exception {
    public ClienteBloqueadoException(String mensagem) { super(mensagem); }
}

// ======================================================================

// cliente mais novo que a classificacao indicativa do filme
class ClassificacaoIndevidaException extends Exception {
    public ClassificacaoIndevidaException(String mensagem) { super(mensagem); }
}