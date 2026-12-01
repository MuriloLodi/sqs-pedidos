package br.edu.utfpr.pedidos.comum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.profiles.Profile;
import software.amazon.awssdk.profiles.ProfileFile;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.SqsClientBuilder;

import java.net.URI;
import java.util.Optional;

public final class ConfiguracaoAws {

    private static final Logger LOG = LoggerFactory.getLogger(ConfiguracaoAws.class);
    private static final String REGIAO_PADRAO = "us-east-1";

    private ConfiguracaoAws() {
    }

    public static SqsClient criarClienteSqs() {
        String nomePerfil = variavel("AWS_PROFILE").orElse("default");
        Optional<Profile> perfil = ProfileFile.defaultProfileFile().profile(nomePerfil);

        String regiao = variavel("AWS_REGION")
                .or(() -> perfil.flatMap(p -> p.property("region")))
                .orElse(REGIAO_PADRAO);

        Optional<String> endpoint = variavel("SQS_ENDPOINT")
                .or(() -> perfil.flatMap(p -> p.property("endpoint_url")));

        SqsClientBuilder builder = SqsClient.builder()
                .region(Region.of(regiao))
                .credentialsProvider(DefaultCredentialsProvider.builder().profileName(nomePerfil).build());

        endpoint.ifPresentOrElse(
                url -> {
                    LOG.info("Usando endpoint customizado {} (perfil '{}', região {})", url, nomePerfil, regiao);
                    builder.endpointOverride(URI.create(url));
                },
                () -> LOG.info("Usando endpoint padrão da AWS (perfil '{}', região {})", nomePerfil, regiao));

        return builder.build();
    }

    private static Optional<String> variavel(String nome) {
        return Optional.ofNullable(System.getenv(nome)).filter(v -> !v.isBlank());
    }
}
