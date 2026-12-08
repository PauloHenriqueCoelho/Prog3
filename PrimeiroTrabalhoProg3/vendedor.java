public class vendedor extends funcionario {
    public vendedor(String nome, String matricula, double salario) {
        super(nome, matricula, salario);
    }

    @Override
    public double calcularSalario() {
        return getSalario() * 1.10; // Salário base + 10%
    }
}
