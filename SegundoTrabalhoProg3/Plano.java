// os 3 planos de cliente e o desconto de cada um (0.10 = 10%)
enum Plano {
    COMUM(0.0), ESTUDANTE(0.10), PREMIUM(0.20);

    private final double desconto;

    Plano(double desconto) { this.desconto = desconto; }

    public double getDesconto() { return desconto; }
}
