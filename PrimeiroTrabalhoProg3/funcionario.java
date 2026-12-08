public abstract class funcionario{

    //atributos
    private String nome;
    private String matricula;
    private double salario;

    //construtor
    public funcionario(String nome, String matricula, double salario){
        this.matricula = matricula;
        this.nome = nome;
        this.salario = salario;
    }

    //getters
    public String getNome(){
        return nome;
    }

    public String getMatricula(){
        return matricula;
    }

    public double getSalario(){
        return salario;
    }

    public abstract double calcularSalario(); //isso daq é uma classe abstrata, meio q um contrato que as outras classes que vao herdar da super precisam implementar obrigatoriamente
}