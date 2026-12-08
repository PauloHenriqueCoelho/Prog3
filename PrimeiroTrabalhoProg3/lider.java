public class lider extends funcionario {
    public lider(String nome, String matricula, double salario){
        super( nome, matricula, salario);
    };

    @Override
    public double calcularSalario(){
        return (getSalario() + 1.500) * 2;
    }
}
