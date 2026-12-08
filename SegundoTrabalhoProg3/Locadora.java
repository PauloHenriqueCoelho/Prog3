import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Guarda os dados e as regras do sistema, Padrao Singleton: existe uma unica Locadora */
public class Locadora implements Serializable {

    // nome do arquivo onde os dados ficam salvos
    private static final String ARQUIVO = "dados.bin";

    // a unica locadora que existe, todo mundo usa essa
    private static Locadora instancia;

    // as 3 listas que guardam tudo do sistema
    private List<Filme> filmes = new ArrayList<>();
    private List<Cliente> clientes = new ArrayList<>();
    private List<Locacao> locacoes = new ArrayList<>();

    // construtor privado pra ninguem dar new Locadora(), so da pra pegar pelo getInstancia()
    private Locadora() {
    }

    // pega a locadora, se ainda nao existe, tenta ler do arquivo
    // se o arquivo nao existir (primeira vez rodando), cria uma nova com dados de exemplo
    public static Locadora getInstancia() {
        if (instancia == null) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ARQUIVO))) {
                instancia = (Locadora) in.readObject();
            } catch (Exception e) {
                instancia = new Locadora();
                instancia.dadosDeExemplo();
            }
        }
        return instancia;
    }

    // grava a locadora inteira no arquivo (serializacao)
    // e chamado sempre que alguma coisa muda, assim nao perde nada se fechar o programa
    public void salvar() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(ARQUIVO))) {
            out.writeObject(this);
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
    }

    // filmes e clientes pra ja ter o que testar na primeira vez
    // (o Diego tem 13 anos de proposito, pra testar a classificacao indicativa)
    private void dadosDeExemplo() {
        filmes.add(new FilmeLancamento("Duna: Parte Dois", "Ficção", 2024, 166, 14, 2));
        filmes.add(new FilmeLancamento("Pecadores", "Terror", 2025, 137, 16, 1));
        filmes.add(new FilmeCatalogo("Interestelar", "Ficção", 2014, 169, 10, 3));
        filmes.add(new FilmeCatalogo("Parasita", "Suspense", 2019, 132, 16, 2));
        filmes.add(new FilmeClassico("O Poderoso Chefão", "Crime", 1972, 175, 14, 1));
        filmes.add(new FilmeClassico("Casablanca", "Romance", 1942, 102, 10, 1));
        filmes.add(new FilmeInfantil("Toy Story", "Animação", 1995, 81, 0, 3));
        filmes.add(new FilmeInfantil("Shrek", "Animação", 2001, 90, 0, 2));
        clientes.add(new Cliente("Ana Souza", "52998224725", LocalDate.of(1995, 3, 12), Plano.PREMIUM));
        clientes.add(new Cliente("Bruno Lima", "11144477735", LocalDate.of(2003, 8, 25), Plano.ESTUDANTE));
        clientes.add(new Cliente("Diego Ferreira", "12345678909", LocalDate.of(2013, 5, 30), Plano.COMUM));
    }

    // ---------------- Cadastros ----------------

    // adiciona na lista e ja salva no arquivo
    public void cadastrarFilme(Filme f) {
        filmes.add(f);
        salvar();
    }

    public void cadastrarCliente(Cliente c) {
        clientes.add(c);
        salvar();
    }

    public List<Filme> getFilmes() { return filmes; }
    public List<Cliente> getClientes() { return clientes; }

    // busca com filtros, um em cima do outro, o filme so passa se passar nos 4
    // campo vazio (ou "Todas") significa que o filtro nao e aplicado
    public List<Filme> buscar(String texto, String genero, String categoria, boolean soDisponiveis) {
        return filmes.stream()
                .filter(f -> f.getTitulo().toLowerCase().contains(texto.toLowerCase()))
                .filter(f -> genero.isEmpty() || f.getGenero().equalsIgnoreCase(genero))
                .filter(f -> categoria.equals("Todas") || f.getCategoria().equals(categoria))
                .filter(f -> !soDisponiveis || f.getDisponiveis() > 0)
                .collect(Collectors.toList());
    }

    // ---------------- Locacao e devolucao ----------------

    // o cliente tem algum item pendente que ja passou do prazo?
    public boolean temPendencia(Cliente c) {
        return itensPendentes().stream().anyMatch(i -> i.getLocacao().getCliente() == c && i.isAtrasado());
    }

    // as 3 regras pra poder alugar, se quebrar alguma, lanca a excecao
    // correspondente e a Tela mostra a mensagem pro usuario
    public void validar(Cliente c, Filme f) throws ClienteBloqueadoException, ClassificacaoIndevidaException,
            FilmeIndisponivelException {
        // regra 1: cliente com filme atrasado nao aluga
        if (temPendencia(c)) {
            throw new ClienteBloqueadoException(c.getNome() + " tem filmes atrasados e não pode alugar.");
        }
        // regra 2: idade tem que bater com a classificacao do filme
        if (c.getIdade() < f.getClassificacao()) {
            throw new ClassificacaoIndevidaException(f.getTitulo() + " é para maiores de " + f.getClassificacao()
                    + " anos e " + c.getNome() + " tem " + c.getIdade() + ".");
        }
        // regra 3: precisa ter copia na prateleira
        if (f.getDisponiveis() <= 0) {
            throw new FilmeIndisponivelException(f.getTitulo() + " não tem cópias disponíveis.");
        }
    }

    // so monta a locacao (e calcula o total), ainda nao confirma nada
    // serve pra mostrar o resumo pro usuario aprovar antes
    public Locacao criarLocacao(Cliente c, List<Filme> carrinho) {
        return new Locacao(locacoes.size() + 1, c, LocalDate.now(), carrinho);
    }

    // aqui sim vale: tira 1 copia de cada filme do estoque, guarda a locacao e salva
    public void confirmar(Locacao l) {
        for (ItemLocacao i : l.getItens()) i.getFilme().setDisponiveis(i.getFilme().getDisponiveis() - 1);
        locacoes.add(l);
        salvar();
    }

    // todos os itens que ainda nao foram devolvidos, de todas as locacoes
    public List<ItemLocacao> itensPendentes() {
        return locacoes.stream().flatMap(l -> l.getItens().stream())
                .filter(i -> !i.isDevolvido())
                .collect(Collectors.toList());
    }

    // o item cuida de calcular a multa e devolver a copia pro estoque, aqui so salva
    public void devolver(ItemLocacao item, LocalDate data) {
        item.devolver(data);
        salvar();
    }

    // escreve o comprovante num arquivo .txt
    public void gerarComprovante(String nome, String texto) {
        try {
            Files.write(Paths.get(nome), texto.getBytes("UTF-8"));
        } catch (IOException e) {
            System.out.println("Erro ao gravar comprovante: " + e.getMessage());
        }
    }

    // ---------------- Relatorios (com Streams) ----------------

    // conta quantas vezes cada titulo foi alugado e ordena do maior pro menor
    public String relatorioMaisAlugados() {
        Map<String, Long> contagem = locacoes.stream().flatMap(l -> l.getItens().stream())
                .collect(Collectors.groupingBy(i -> i.getFilme().getTitulo(), Collectors.counting()));
        StringBuilder sb = new StringBuilder("FILMES MAIS ALUGADOS\n\n");
        contagem.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> sb.append(e.getValue()).append("x  ").append(e.getKey()).append("\n"));
        return sb.toString();
    }

    // faturamento = locacoes feitas no periodo + multas cobradas no periodo
    // as multas contam pela data da devolucao, as locacoes pela data do aluguel
    public String relatorioFaturamento(LocalDate inicio, LocalDate fim) {
        double locs = locacoes.stream()
                .filter(l -> !l.getData().isBefore(inicio) && !l.getData().isAfter(fim))
                .mapToDouble(Locacao::getTotal).sum();
        double multas = locacoes.stream().flatMap(l -> l.getItens().stream())
                .filter(i -> i.isDevolvido() && !i.getDataDevolucao().isBefore(inicio) && !i.getDataDevolucao().isAfter(fim))
                .mapToDouble(ItemLocacao::getMulta).sum();
        return String.format("FATURAMENTO DE %s A %s%n%nLocações: R$ %.2f%nMultas:   R$ %.2f%nTotal:    R$ %.2f%n",
                inicio, fim, locs, multas, locs + multas);
    }

    // lista so os itens pendentes que ja estouraram o prazo
    public String relatorioAtrasos() {
        StringBuilder sb = new StringBuilder("LOCAÇÕES EM ATRASO\n\n");
        itensPendentes().stream().filter(ItemLocacao::isAtrasado)
                .forEach(i -> sb.append(i.getLocacao().getCliente().getNome()).append(" - ")
                        .append(i.getFilme().getTitulo()).append(" - ")
                        .append(i.diasAtraso(LocalDate.now())).append(" dia(s) de atraso\n"));
        return sb.toString();
    }

    // tudo que um cliente ja alugou, com data de devolucao e multa quando tiver
    public String relatorioHistorico(Cliente c) {
        StringBuilder sb = new StringBuilder("HISTÓRICO DE " + c.getNome().toUpperCase() + "\n\n");
        locacoes.stream().filter(l -> l.getCliente() == c)
                .flatMap(l -> l.getItens().stream())
                .forEach(i -> sb.append(i.getLocacao().getData()).append("  ").append(i.getFilme().getTitulo())
                        .append(i.isDevolvido() ? "  devolvido em " + i.getDataDevolucao() : "  (não devolvido)")
                        .append(i.getMulta() > 0 ? String.format("  multa R$ %.2f", i.getMulta()) : "")
                        .append("\n"));
        return sb.toString();
    }
}
