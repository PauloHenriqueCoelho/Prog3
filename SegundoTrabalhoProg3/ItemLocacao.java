import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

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
