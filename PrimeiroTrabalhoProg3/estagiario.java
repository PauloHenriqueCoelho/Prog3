public class estagiario extends funcionario {
 
    public estagiario(String nome, String matricula, double salario) {
        super(nome, matricula, salario);
    }
 
    @Override
    public double calcularSalario() {
        return getSalario() * 0.5;
    }
}