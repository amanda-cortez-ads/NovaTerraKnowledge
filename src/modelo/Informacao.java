
package modelo;

public class Informacao {

    // Atributos
    private String categoria;
    private String titulo;
    private String descricao;
    private String fonte;

    // Construtor
    public Informacao(String categoria, String titulo,
                      String descricao, String fonte) {

        this.categoria = categoria;
        this.titulo = titulo;
        this.descricao = descricao;
        this.fonte = fonte;
    }

    // Métodos getters
    public String getCategoria() {
        return categoria;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getFonte() {
        return fonte;
    }
}
