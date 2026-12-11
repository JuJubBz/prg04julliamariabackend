package br.com.ifba.infrastructure.client;

import br.com.ifba.usuario.dto.UsuarioPostRequestDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Cliente HTTP da API RiffReview, feito com o WebClient do Spring.
 *
 * <p>O {@link WebClient} é criado pelo builder com a URL base lida de
 * {@code api.base-url} no application.properties. As chamadas usam {@code block()}
 * para esperar a resposta, então funcionam de forma síncrona.</p>
 */
@Component
public class SpringClient {

    private final WebClient webClient;

    /**
     * @param builder builder do WebClient configurado pelo Spring Boot
     * @param baseUrl endereço da API consumida (ex.: http://localhost:8080)
     */
    public SpringClient(WebClient.Builder builder, @Value("${api.base-url:http://localhost:8080}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    /**
     * Requisição GET: busca a primeira página de álbuns.
     *
     * @return corpo da resposta (JSON da página) como texto
     */
    public String listarAlbuns() {
        return webClient.get()
                .uri("/api/albuns/findall")
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }

    /**
     * Requisição POST: cadastra um usuário.
     *
     * @param usuarioPostRequestDto nome, e-mail e senha do novo usuário
     * @return corpo da resposta (dados públicos do usuário) como texto
     */
    public String cadastrarUsuario(UsuarioPostRequestDto usuarioPostRequestDto) {
        return webClient.post()
                .uri("/api/auth/cadastro")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(usuarioPostRequestDto), UsuarioPostRequestDto.class)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}
