import java.io.Serializable;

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
