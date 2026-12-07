package cliente;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLParameters;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Cliente {

    private static final String HOST = "127.0.0.1";
    private static final int PORTA = 8443;

    public static void main(String[] args) {

        // Configuracao do certificado confiavel
        System.setProperty("javax.net.ssl.trustStore",
                "seguranca/cliente-truststore.p12");

        String senha = System.getenv("NOVATERRA_TRUSTSTORE_PASSWORD");

        if (senha == null || senha.isBlank()) {
            System.out.println("Senha do cliente nao configurada.");
            return;
        }

        System.setProperty("javax.net.ssl.trustStorePassword", senha);

        System.setProperty("javax.net.ssl.trustStoreType",
                "PKCS12");

        SSLSocketFactory fabrica
                = (SSLSocketFactory) SSLSocketFactory.getDefault();

        try (
                SSLSocket socket
                = (SSLSocket) fabrica.createSocket(HOST, PORTA); BufferedReader entrada = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8)); PrintWriter saida = new PrintWriter(
                new OutputStreamWriter(
                        socket.getOutputStream(),
                        StandardCharsets.UTF_8), true); Scanner teclado = new Scanner(System.in)) {

            // Definir protocolos seguros
            socket.setEnabledProtocols(
                    new String[]{"TLSv1.3", "TLSv1.2"});

            // Validar a identidade do servidor
            SSLParameters parametros = socket.getSSLParameters();

            parametros.setEndpointIdentificationAlgorithm("HTTPS");

            socket.setSSLParameters(parametros);

            // Estabelecer conexao criptografada
            socket.startHandshake();

            System.out.println("Conectado ao servidor com seguranca!");

            System.out.println("Protocolo: "
                    + socket.getSession().getProtocol());

            System.out.println("Cifra: "
                    + socket.getSession().getCipherSuite());

            while (true) {

                exibirMenu();

                String opcao = teclado.nextLine().trim();
                String categoria;

                switch (opcao) {

                    case "1":
                        categoria = "PRODUTOS";
                        break;

                    case "2":
                        categoria = "GARANTIAS";
                        break;

                    case "3":
                        categoria = "PROCEDIMENTOS";
                        break;

                    case "4":
                        categoria = "FAQ";
                        break;

                    case "0":
                        saida.println("SAIR");
                        System.out.println(entrada.readLine());
                        return;

                    default:
                        System.out.println("Opcao invalida!");
                        continue;
                }

                System.out.println();
                System.out.print("Digite a palavra-chave: ");

                String palavraChave = teclado.nextLine().trim();

                // Enviar consulta pelo canal criptografado
                saida.println("CONSULTAR|" + categoria
                        + "|" + palavraChave);

                System.out.println();
                System.out.println("RESULTADO DA CONSULTA");
                System.out.println("==============================");

                String resposta;

                while ((resposta = entrada.readLine()) != null
                        && !resposta.equals("FIM")) {

                    System.out.println(resposta);
                }

                if (resposta == null) {
                    System.out.println("Servidor desconectado.");
                    return;
                }

                System.out.println();
                System.out.println("Pressione ENTER para continuar.");
                teclado.nextLine();
            }

        } catch (IOException e) {

            System.out.println("Erro de comunicacao segura: "
                    + e.getMessage());
        }
    }

    private static void exibirMenu() {

        System.out.println();
        System.out.println("==============================");
        System.out.println("NOVA TERRA KNOWLEDGE");
        System.out.println("CENTRAL DE CONHECIMENTO");
        System.out.println("==============================");
        System.out.println("1 - Consultar produtos");
        System.out.println("2 - Consultar garantias");
        System.out.println("3 - Consultar procedimentos");
        System.out.println("4 - Consultar duvidas frequentes");
        System.out.println("0 - Sair");
        System.out.println("==============================");
        System.out.print("Escolha uma opcao: ");
    }
}
