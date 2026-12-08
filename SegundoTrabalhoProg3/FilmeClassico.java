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
