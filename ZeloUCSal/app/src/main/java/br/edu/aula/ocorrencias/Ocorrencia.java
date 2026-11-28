package br.edu.aula.ocorrencias;

public class Ocorrencia {

    public static final String STATUS_ABERTA = "Aberta";
    public static final String STATUS_ANDAMENTO = "Em andamento";
    public static final String STATUS_RESOLVIDA = "Resolvida";

    public static final String[] STATUS = {STATUS_ABERTA, STATUS_ANDAMENTO, STATUS_RESOLVIDA};

    public static final String[] CATEGORIAS = {
            "Infraestrutura", "Limpeza", "Segurança", "Equipamento", "Outros"
    };

    private long id;
    private String titulo;
    private String categoria;
    private String descricao;
    private String localizacao;
    private String cep;
    private String endereco;
    private String caminhoFoto;
    private String status;
    private String dataCriacao;

    public Ocorrencia(String titulo, String categoria, String descricao, String localizacao,
                      String cep, String endereco, String caminhoFoto, String status,
                      String dataCriacao) {
        this.titulo = titulo;
        this.categoria = categoria;
        this.descricao = descricao;
        this.localizacao = localizacao;
        this.cep = cep;
        this.endereco = endereco;
        this.caminhoFoto = caminhoFoto;
        this.status = status;
        this.dataCriacao = dataCriacao;
    }

    public Ocorrencia(long id, String titulo, String categoria, String descricao,
                      String localizacao, String cep, String endereco, String caminhoFoto,
                      String status, String dataCriacao) {
        this(titulo, categoria, descricao, localizacao, cep, endereco, caminhoFoto, status,
                dataCriacao);
        this.id = id;
    }

    public long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getCategoria() { return categoria; }
    public String getDescricao() { return descricao; }
    public String getLocalizacao() { return localizacao; }
    public String getCep() { return cep; }
    public String getEndereco() { return endereco; }
    public String getCaminhoFoto() { return caminhoFoto; }
    public String getStatus() { return status; }
    public String getDataCriacao() { return dataCriacao; }

    public boolean temFoto() {
        return caminhoFoto != null && !caminhoFoto.isEmpty();
    }
}
