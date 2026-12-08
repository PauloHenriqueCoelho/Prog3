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
