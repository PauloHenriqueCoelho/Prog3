// contrato: toda classe que implementar isso e obrigada a ter esses 3 metodos
// o Filme implementa, entao todas as categorias precisam responder isso
interface Calculavel {
    double calcularValorLocacao();
    double calcularMulta(long diasAtraso);
    int getPrazo();
}
