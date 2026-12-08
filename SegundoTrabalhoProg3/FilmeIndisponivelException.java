// as 3 excecoes abaixo sao erros de regra de negocio, lancadas pelo validar() da Locadora
// a Tela pega elas e mostra a mensagem num JOptionPane

// nao tem copia disponivel do filme
class FilmeIndisponivelException extends Exception {
    public FilmeIndisponivelException(String mensagem) { super(mensagem); }
}
