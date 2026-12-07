# Nova Terra Knowledge

## Objetivo

Central de conhecimento comercial da Nova Terra Tecnologia
para consulta de produtos, garantias, procedimentos e
dúvidas frequentes, utilizando arquitetura cliente-servidor
com comunicação segura TLS.

## Requisitos

- Java JDK 21
- Apache NetBeans IDE 32
- Terminal Linux com keytool

## 1. Gerar os certificados

Na pasta raiz do projeto, execute:

    mkdir -p seguranca

    keytool -genkeypair -alias novaterra \
    -keyalg RSA -keysize 2048 -validity 365 \
    -storetype PKCS12 \
    -keystore seguranca/servidor.p12 \
    -dname "CN=localhost" \
    -ext "SAN=dns:localhost,ip:127.0.0.1"

    keytool -exportcert -alias novaterra \
    -keystore seguranca/servidor.p12 \
    -file seguranca/servidor.cer -rfc

    keytool -importcert -alias novaterra \
    -file seguranca/servidor.cer \
    -keystore seguranca/cliente-truststore.p12 \
    -storetype PKCS12

    chmod 600 seguranca/servidor.p12

Defina as senhas quando solicitado e confirme a
importação do certificado gerado.

## 2. Configurar as senhas

    read -s -p "Senha do servidor: " NOVATERRA_KEYSTORE_PASSWORD
    export NOVATERRA_KEYSTORE_PASSWORD

    read -s -p "Senha do cliente: " NOVATERRA_TRUSTSTORE_PASSWORD
    export NOVATERRA_TRUSTSTORE_PASSWORD

Informe as respectivas senhas criadas anteriormente.

## 3. Executar a aplicação

Abra o NetBeans pelo mesmo terminal.
Exemplo de instalação via Snap no Ubuntu:

    /snap/bin/netbeans --jdkhome /usr/lib/jvm/java-21-openjdk-amd64 &

- Abra o projeto NovaTerraKnowledge.
- Execute Servidor.java (Shift + F6).
- Execute Cliente.java (Shift + F6).
- Utilize o menu para realizar consultas.
- Selecione a opção 0 para sair.

Servidor: 127.0.0.1
Porta: 8443
Protocolo: TLS 1.3

Projeto Integrador III-A - 2026.
