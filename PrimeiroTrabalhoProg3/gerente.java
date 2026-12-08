public class gerente extends funcionario {
    
    public gerente(String nome, String matricula, double salario){
        super(nome, matricula, salario);
    }

    @Override 
    public double calcularSalario(){
        return getSalario() + 1500.00;
    }

}
