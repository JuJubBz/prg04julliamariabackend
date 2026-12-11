package br.com.ifba;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.ifba.infrastructure.client.SpringClient;
import br.com.ifba.usuario.dto.UsuarioPostRequestDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Sobe a API numa porta aleatória e usa o {@link SpringClient} (WebClient) para
 * consumi-la de verdade, por HTTP. Usa um banco H2 próprio para não misturar dados
 * com o {@link ApiIntegrationTest}.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:webclient;DB_CLOSE_DELAY=-1;MODE=PostgreSQL")
class SpringClientTest {
    @LocalServerPort int port;
    @Autowired WebClient.Builder builder;
    @Autowired ObjectMapper json;

    @Test void consomeAApiComGetEPost() throws Exception {
        SpringClient client = new SpringClient(builder, "http://localhost:" + port);

        String email = "webclient-" + UUID.randomUUID() + "@exemplo.com";
        JsonNode criado = json.readTree(client.cadastrarUsuario(
                new UsuarioPostRequestDto("Cliente WebClient", email, "senha-segura-123")));
        assertThat(criado.get("email").asText()).isEqualTo(email);
        assertThat(criado.has("senha")).isFalse();

        JsonNode pagina = json.readTree(client.listarAlbuns());
        assertThat(pagina.has("content")).isTrue();
        assertThat(pagina.has("totalElements")).isTrue();
    }
}
