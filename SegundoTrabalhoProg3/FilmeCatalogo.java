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
