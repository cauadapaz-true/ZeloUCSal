package br.edu.aula.ocorrencias;

public class Endereco {

    private final String cep;
    private final String logradouro;
    private final String bairro;
    private final String localidade;
    private final String uf;

    public Endereco(String cep, String logradouro, String bairro, String localidade, String uf) {
        this.cep = cep;
        this.logradouro = logradouro;
        this.bairro = bairro;
        this.localidade = localidade;
        this.uf = uf;
    }

    public String getCep() { return cep; }
    public String getLogradouro() { return logradouro; }
    public String getBairro() { return bairro; }
    public String getLocalidade() { return localidade; }
    public String getUf() { return uf; }

    public String resumo() {
        String texto = "";
        if (!logradouro.isEmpty()) {
            texto += logradouro + ", ";
        }
        if (!bairro.isEmpty()) {
            texto += bairro + " - ";
        }
        return texto + localidade + "/" + uf;
    }
}
