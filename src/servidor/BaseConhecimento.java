
package servidor;

import modelo.Informacao;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class BaseConhecimento {

    private final List<Informacao> informacoes;

    // Construtor
    public BaseConhecimento() {
        informacoes = new ArrayList<>();
    }

    // Carregar informações dos arquivos CSV
    public void carregarInformacoes() throws IOException {

        carregarArquivo("dados/produtos.csv");
        carregarArquivo("dados/garantias.csv");
        carregarArquivo("dados/procedimentos.csv");
        carregarArquivo("dados/faq.csv");
    }

    // Ler um arquivo CSV
    private void carregarArquivo(String caminho) throws IOException {

        try (BufferedReader leitor = Files.newBufferedReader(
                Paths.get(caminho), StandardCharsets.UTF_8)) {

            // Ignorar o cabeçalho
            leitor.readLine();

            String linha;

            while ((linha = leitor.readLine()) != null) {

                String[] campos = linha.split(";", -1);

                if (campos.length == 4) {

                    Informacao informacao = new Informacao(
                            campos[0].trim(),
                            campos[1].trim(),
                            campos[2].trim(),
                            campos[3].trim()
                    );

                    informacoes.add(informacao);
                }
            }
        }
    }

    // Pesquisar informações por categoria e palavra-chave
    public List<Informacao> pesquisar(String categoria,
                                     String palavraChave) {

        List<Informacao> resultados = new ArrayList<>();

        String termo = palavraChave.trim()
                .toLowerCase(Locale.ROOT);

        for (Informacao informacao : informacoes) {

            boolean categoriaCorreta =
                    informacao.getCategoria()
                    .equalsIgnoreCase(categoria);

            boolean termoEncontrado =
                    informacao.getTitulo()
                    .toLowerCase(Locale.ROOT).contains(termo)
                    ||
                    informacao.getDescricao()
                    .toLowerCase(Locale.ROOT).contains(termo);

            if (categoriaCorreta && termoEncontrado) {
                resultados.add(informacao);
            }
        }

        return resultados;
    }

    // Retornar quantidade de informações carregadas
    public int getQuantidade() {
        return informacoes.size();
    }
}
