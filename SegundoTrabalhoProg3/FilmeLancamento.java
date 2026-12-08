// as 4 categorias abaixo herdam de Filme e so mudam prazo, preco por dia e multa por dia
// isso e o polimorfismo: a Locadora chama calcularMulta() sem saber de qual categoria e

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
