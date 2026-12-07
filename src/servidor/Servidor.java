package servidor;

import modelo.Informacao;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLSocket;
import java.net.InetAddress;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Servidor {

    private static final int PORTA = 8443;

    public static void main(String[] args) {

        // Configuracao do certificado digital
        System.setProperty("javax.net.ssl.keyStore",
                "seguranca/servidor.p12");

        String senha = System.getenv("NOVATERRA_KEYSTORE_PASSWORD");

        if (senha == null || senha.isBlank()) {
            System.out.println("Senha do servidor nao configurada.");
            return;
        }

        System.setProperty("javax.net.ssl.keyStorePassword", senha);

        System.setProperty("javax.net.ssl.keyStoreType",
                "PKCS12");

        BaseConhecimento base = new BaseConhecimento();

        try {

            base.carregarInformacoes();

            System.out.println("==============================");
            System.out.println("NOVA TERRA KNOWLEDGE");
            System.out.println("SERVIDOR SEGURO TLS");
            System.out.println("==============================");

            System.out.println("Informacoes carregadas: "
                    + base.getQuantidade());

            SSLServerSocketFactory fabrica
                    = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

            try (SSLServerSocket servidor
                    = (SSLServerSocket) fabrica.createServerSocket(
                            PORTA, 50,
                            InetAddress.getByName("127.0.0.1"))) {

                servidor.setEnabledProtocols(
                        new String[]{"TLSv1.3", "TLSv1.2"});

                System.out.println("Servidor seguro iniciado.");
                System.out.println("Porta: " + PORTA);
                System.out.println("Criptografia TLS habilitada.");

                while (true) {

                    System.out.println("Aguardando conexao segura...");

                    try (SSLSocket cliente
                            = (SSLSocket) servidor.accept()) {

                        // Estabelecer comunicacao criptografada
                        cliente.startHandshake();

                        System.out.println("Cliente conectado com seguranca!");

                        System.out.println("Protocolo: "
                                + cliente.getSession().getProtocol());

                        System.out.println("Cifra: "
                                + cliente.getSession().getCipherSuite());

                        atenderCliente(cliente, base);

                    } catch (IOException e) {

                        System.out.println("Erro na comunicacao segura: "
                                + e.getMessage());
                    }
                }
            }

        } catch (IOException e) {

            System.out.println("Erro no servidor: "
                    + e.getMessage());
        }
    }

    private static void atenderCliente(
            SSLSocket cliente, BaseConhecimento base)
            throws IOException {

        BufferedReader entrada = new BufferedReader(
                new InputStreamReader(
                        cliente.getInputStream(),
                        StandardCharsets.UTF_8));

        PrintWriter saida = new PrintWriter(
                new OutputStreamWriter(
                        cliente.getOutputStream(),
                        StandardCharsets.UTF_8), true);

        String solicitacao;

        while ((solicitacao = entrada.readLine()) != null) {

            System.out.println("Solicitacao recebida: "
                    + solicitacao);

            if (solicitacao.equalsIgnoreCase("SAIR")) {

                saida.println("Conexao encerrada.");
                break;
            }

            String[] partes = solicitacao.split("\\|", 3);

            if (partes.length == 3
                    && partes[0].equalsIgnoreCase("CONSULTAR")) {

                String categoria = partes[1];
                String palavraChave = partes[2];

                List<Informacao> resultados
                        = base.pesquisar(categoria, palavraChave);

                if (resultados.isEmpty()) {

                    saida.println("Nenhuma informacao encontrada.");

                } else {

                    saida.println("Resultados encontrados: "
                            + resultados.size());

                    for (Informacao info : resultados) {

                        saida.println("------------------------------");
                        saida.println("Titulo: " + info.getTitulo());
                        saida.println("Descricao: " + info.getDescricao());
                        saida.println("Fonte: " + info.getFonte());
                    }
                }

            } else {

                saida.println("Solicitacao invalida.");
            }

            saida.println("FIM");
        }

        System.out.println("Cliente desconectado.");
    }
}
