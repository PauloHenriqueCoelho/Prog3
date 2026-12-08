import java.util.ArrayList;
import java.util.List;

public class main {
    public static void main(String[] args) {
        // cria a lista de funcionarios
        List<funcionario> funcionarios = new ArrayList<>();

        funcionarios.add(new gerente("Carlos Eduardo", "G001", 6300.00));
        funcionarios.add(new vendedor("Joao Victor", "V001", 2500.00));
        funcionarios.add(new estagiario("Humberto Henrique", "E001", 1200.00));
        funcionarios.add(new lider("Ryan", "L001", 7200.00));

        System.out.println("----FOLHA DE PAGAMENTO----\n");

        double soma = 0;

        // percorre a lista
        for (funcionario f : funcionarios) {
            System.out.println("Nome: " + f.getNome());
            System.out.println("Matricula: " + f.getMatricula());

            System.out.println("Cargo: " + f.getClass().getSimpleName());
            System.out.printf("Salario Final: R$ %.2f\n", f.calcularSalario());
            System.out.println("-----------------------------------");
        }
    }
}