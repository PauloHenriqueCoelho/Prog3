import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;

// dados do cliente, a idade nao e guardada, e calculada pela data de nascimento
class Cliente implements Serializable {
    private String nome, cpf;
    private LocalDate nascimento;
    private Plano plano;

    public Cliente(String nome, String cpf, LocalDate nascimento, Plano plano) {
        this.nome = nome;
        this.cpf = cpf;
        this.nascimento = nascimento;
        this.plano = plano;
    }

    // calcula na hora, assim nunca fica desatualizada
    public int getIdade() { return Period.between(nascimento, LocalDate.now()).getYears(); }

    public String getNome() { return nome; } //pegar nome
    public String getCpf() { return cpf; } //peegar CPF
    public LocalDate getNascimento() { return nascimento; } //pegar nascimento
    public Plano getPlano() { return plano; } //pegar plano

    // validacao do CPF pelos dois digitos verificadores
    // static porque nao precisa de um cliente criado pra testar um CPF
    public static boolean cpfValido(String cpf) { // aqui verifica se o cpf e valido
        cpf = cpf.replaceAll("\\D", ""); // tira tudo que nao e numero (pontos e traco)
        // tem que ter 11 digitos e nao pode ser tudo igual (tipo 111.111.111-11)
        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) return false;
        // t = 9 confere o primeiro digito verificador, t = 10 confere o segundo
        for (int t = 9; t < 11; t++) {
            int soma = 0;
            for (int i = 0; i < t; i++) soma += (cpf.charAt(i) - '0') * (t + 1 - i);
            int digito = (soma * 10) % 11 % 10;
            if (cpf.charAt(t) - '0' != digito) return false;
        }
        return true;
    }

    @Override
    public String toString() { return nome; }
}
