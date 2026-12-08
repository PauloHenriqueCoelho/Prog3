import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
