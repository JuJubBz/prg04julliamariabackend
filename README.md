# RiffReview — API de avaliações musicais

Para o guia detalhado de alterações, arquitetura, fluxos, configuração, exemplos e endpoints, consulte [DOCUMENTACAO_PROJETO.md](DOCUMENTACAO_PROJETO.md). Para as decisões técnicas, consulte também [DOCUMENTACAO_TECNICA.md](DOCUMENTACAO_TECNICA.md).

Backend REST para pesquisar itens musicais, publicar avaliações e votar se uma avaliação é útil. A API permite consultas públicas; cadastro, publicação, alteração, exclusão e votos exigem autenticação.

## Tecnologias e requisitos

- Java 17 e Maven 3.6 ou superior;
- Spring Boot 3.3.5, Spring Web, Spring Data JPA, Spring Security e Bean Validation;
- Spring WebFlux, usado só pelo `WebClient` (a API continua rodando sobre o Spring Web);
- Lombok para gerar os construtores de dependências e os getters/setters dos DTOs;
- ModelMapper (via `ObjectMapperUtil`) para converter entidades em DTOs e vice-versa;
- PostgreSQL para execução normal; H2 para testes;
- JWT HS256 para autenticação e Springdoc OpenAPI para explorar a API.

## Banco de dados e execução

Crie um banco PostgreSQL vazio chamado `avaliacao_musical` e configure as variáveis de ambiente abaixo, se os valores locais não forem adequados:

| Variável | Padrão local | Uso |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/avaliacao_musical` | URL JDBC |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha do banco |
| `JWT_SECRET` | segredo de desenvolvimento | Segredo HS256 com ao menos 32 bytes |
| `JWT_EXPIRATION_MS` | `86400000` | Validade do token em milissegundos |

Os padrões facilitam a execução local e não são adequados para produção. Defina um segredo aleatório próprio fora do código antes de publicar a aplicação. O Hibernate atualiza o esquema (`ddl-auto=update`); em produção, prefira migrações versionadas.

Na raiz do projeto, execute `mvn spring-boot:run`. A API ficará em `http://localhost:8080`. Para validar o código, execute `mvn test`.

## Arquitetura

O código está em `src/main/java/br/com/ifba` e segue o padrão de pacotes do projeto anterior:

- `album`, `artista`, `banda` e `musica`: cada domínio tem `IController`, controller, dto, entity, repository, `IService` e service;
- `avaliacao`: `AvaliacaoIController`/`AvaliacaoController` e `AvaliacaoIService`/`AvaliacaoService`, além de DTOs, entidades e repositórios de avaliação/voto;
- `catalogo`: `CatalogoIController`/`CatalogoController` e `CatalogoIService`/`CatalogoService` para operações agregadas;
- `usuario`: `UsuarioIController`/`UsuarioController` e `UsuarioIService`/`UsuarioService` para cadastro, login e manutenção da própria conta, além dos DTOs;
- `infrastructure/config`: segurança (JWT e `SecurityConfig`);
- `infrastructure/entity` e `infrastructure/repository`: entidade e repositório-base de item musical;
- `infrastructure/mapper`: `ObjectMapperUtil`, que converte entidades e DTOs com o ModelMapper;
- `infrastructure/exception`: `BusinessException` e especializações, `ApiErrorResponse` e `ApiExceptionHandler`;
- `infrastructure/client`: `SpringClient`, cliente HTTP da própria API feito com o `WebClient`;
- `MusicalReviewsApplication.java`: classe principal no pacote raiz, para o Spring localizar os domínios e a infraestrutura.

Cada controller recebe HTTP e delega ao service do próprio domínio; services usam repositories para acessar entidades persistidas. Um controller não chama outro controller. As entidades musicais estendem `ItemMusical` e usam herança JPA `SINGLE_TABLE`; cada tipo tem seu repositório e serviço próprios.

### DTOs

Nenhum endpoint recebe ou devolve entidades JPA. Cada domínio tem, no pacote `dto`:

- `XPostRequestDto`: corpo do cadastro (`POST`), sem `id`, com as validações (`@NotBlank`, `@Size`...);
- `XPutRequestDto`: corpo da atualização (`PUT`); o `id` vai na URL;
- `XGetResponseDto`: o que a API devolve, sem dados sensíveis (o usuário nunca expõe senha ou hash).

Avaliações também têm `VotoPostRequestDto`, e o login usa `LoginPostRequestDto` e `TokenGetResponseDto`. Os nomes dos campos JSON não mudaram em relação à versão anterior.

As conversões usam o `ObjectMapperUtil` (`map` e `mapAll`). Nos domínios de álbum, artista, banda e música, a conversão é feita no controller e o service trabalha com a entidade. Em avaliação, usuário e catálogo, o service devolve o DTO, porque a resposta depende de dados que só ele tem: contagem de votos, autor e item da avaliação, e hash da senha. A exceção é o `findAll` paginado de usuário: o service devolve `Page<Usuario>` e o controller converte com `page.map`, já que o DTO de resposta não tem a senha.

### Exceções

Os services lançam exceções próprias, todas em `infrastructure/exception`:

| Exceção | Status |
| --- | --- |
| `BusinessException` | 400 |
| `NotFoundException` | 404 |
| `ConflictException` | 409 |
| `UnauthorizedException` | 401 |
| `ForbiddenException` | 403 |

O `ApiExceptionHandler` (`@RestControllerAdvice`, estende `ResponseEntityExceptionHandler`) converte essas exceções, os erros de validação e os erros do próprio Spring em `ApiErrorResponse`. Violações do banco (registro duplicado ou vinculado a outros cadastros) viram 409, e erros inesperados viram 500 sem expor detalhes. O stack trace só é incluído na resposta com `server.error.include-exception=true`.

### Validação de campos

Os DTOs de entrada têm anotações do Bean Validation (`@NotBlank`, `@NotNull`, `@Size`, `@Email`), e os controllers recebem o corpo com `@Valid @RequestBody`. Assim, dados inválidos são barrados antes de chegar ao service. O `ApiExceptionHandler` sobrescreve `handleMethodArgumentNotValid` e devolve 400 com todos os campos inválidos:

```json
{
  "status": 400,
  "mensagem": "Cheque o(s) campo(s) com erro(s).",
  "timestamp": "2026-12-01T19:00:00Z",
  "erros": ["nome: must not be blank", "email: must not be blank", "senha: must not be blank"]
}
```

O texto de cada mensagem vem do Bean Validation, no idioma da JVM.

### Transações

Os métodos dos services que escrevem no banco usam `@Transactional` (na classe ou no método), e as consultas usam `@Transactional(readOnly = true)`. Se algo falhar no meio da operação, a transação inteira é desfeita. Por exemplo, ao excluir uma avaliação, os votos dela só continuam apagados se a avaliação também for. As exceções do projeto estendem `RuntimeException`, então o rollback é automático.

### Paginação

As listagens `findAll` de usuários, álbuns, artistas, bandas e músicas são paginadas com o Spring Data. O controller recebe um `Pageable`, o service devolve um `Page<Entidade>` e o controller converte cada elemento para o DTO de resposta com `page.map(c -> objectMapperUtil.map(c, XGetResponseDto.class))`. Nos repositórios, a busca por nome ganhou uma versão `findByNomeContainingIgnoreCase(String nome, Pageable pageable)`.

Parâmetros aceitos na URL: `page` (começa em 0), `size` (padrão 20) e `sort` (ex.: `sort=nome,desc`). Exemplo: `GET /api/albuns/findall?q=rock&page=0&size=3`. A resposta traz os itens em `content` e os dados da página (`totalElements`, `totalPages`, `size`, `number`, `pageable`...). As listagens de catálogo e de avaliações, e as rotas `findbyname`, continuam devolvendo listas simples.

### Consumo de API com WebClient

O `SpringClient` (`infrastructure/client`) consome a própria API por HTTP. O `WebClient` é montado com o builder e a URL base vem de `api.base-url` no `application.properties` (padrão `http://localhost:8080`, que pode ser trocado pela variável `API_BASE_URL`).

- `listarAlbuns()`: `GET /api/albuns/findall` com `retrieve().bodyToMono(String.class).block()`;
- `cadastrarUsuario(UsuarioPostRequestDto)`: `POST /api/auth/cadastro` com `body(Mono.just(dto), UsuarioPostRequestDto.class)`.

O `block()` espera a resposta e torna a chamada síncrona. O teste `SpringClientTest` sobe a API numa porta aleatória e usa o `SpringClient` para cadastrar um usuário e buscar a página de álbuns.

### Relacionamentos

`Usuario` tem várias avaliações e votos. Cada `Avaliacao` pertence a um único autor e referencia um `ItemMusical`. `Album`, `Artista`, `Banda` e `Musica` especializam essa entidade-base, identificadas pela coluna discriminadora `tipo`. `Voto` liga usuário e avaliação; uma restrição única no banco impede duplicidade.

## Endpoints

As respostas de erro usam JSON com `status`, `mensagem` e `timestamp`; erros de validação também trazem a lista `erros`. Validação usa HTTP 400; recurso inexistente, 404; falta de autenticação, 401; tentativa de alterar avaliação ou conta de outra pessoa, 403; duplicidade, 409. Datas são ISO-8601 em UTC.

| Método e rota | Autenticação | Descrição e respostas |
| --- | --- | --- |
| `POST /api/auth/cadastro` | Não | JSON `{ "nome", "email", "senha" }`; cria conta (201) e nunca retorna senha/hash. |
| `POST /api/auth/login` | Não | JSON `{ "email", "senha" }`; retorna `{ "token", "tipo":"Bearer" }` (200), credenciais inválidas (401). |
| `GET /api/itens?tipo=&q=` | Não | Pesquisa catálogo por tipo opcional (`ARTISTA`, `BANDA`, `ALBUM`, `MUSICA`) e trecho do nome (200). |
| `GET /api/bandas?q=` | Não | Pesquisa itens do tipo banda (200). |
| `GET /api/artistas?q=` | Não | Pesquisa itens do tipo artista (200). |
| `GET /api/albuns?q=` | Não | Pesquisa itens do tipo álbum (200). |
| `GET /api/musicas?q=` | Não | Pesquisa itens do tipo música (200). |
| `POST /api/itens` | Sim | Cria item para compor o catálogo; JSON `{ "tipo", "nome", "artista", "descricao" }` (201). |
| `GET /albuns/findall?q=&page=&size=&sort=` | Não | Lista ou filtra álbuns, paginado (200); mantém `/api/albuns` e o alias legado `/albums`. |
| `GET /albuns/findbyid/{id}` | Não | Busca álbum por ID (200/404). |
| `GET /albuns/findbyname/{nome}` | Não | Pesquisa álbuns pelo nome (200). |
| `POST /albuns/save` | Sim | Cria álbum com nome, artista e descrição (201/409). |
| `PUT /albuns/update/{id}` | Sim | Atualiza álbum (200/404/409). |
| `DELETE /albuns/delete/{id}` | Sim | Exclui álbum (204/404). |
| `GET /api/artistas/findall?q=&page=&size=&sort=` | Não | Lista ou filtra artistas, paginado (também mantém `GET /api/artistas?q=`). |
| `POST /api/artistas/save` | Sim | Cadastra artista (201/409). |
| `PUT /api/artistas/update/{id}` | Sim | Atualiza artista (200/404/409). |
| `DELETE /api/artistas/delete/{id}` | Sim | Exclui artista (204/404). |
| `GET /api/artistas/findbyid/{id}` | Não | Busca artista (200/404). |
| `GET /api/artistas/findbyname/{nome}` | Não | Pesquisa artista por nome (200). |
| `GET /api/bandas/findall?q=&page=&size=&sort=` | Não | Lista ou filtra bandas, paginado (também mantém `GET /api/bandas?q=`). |
| `POST /api/bandas/save` | Sim | Cadastra banda (201/409). |
| `PUT /api/bandas/update/{id}` | Sim | Atualiza banda (200/404/409). |
| `DELETE /api/bandas/delete/{id}` | Sim | Exclui banda (204/404). |
| `GET /api/bandas/findbyid/{id}` | Não | Busca banda (200/404). |
| `GET /api/bandas/findbyname/{nome}` | Não | Pesquisa banda por nome (200). |
| `GET /api/musicas/findall?q=&page=&size=&sort=` | Não | Lista ou filtra músicas, paginado (também mantém `GET /api/musicas?q=`). |
| `POST /api/musicas/save` | Sim | Cadastra música (201/409). |
| `PUT /api/musicas/update/{id}` | Sim | Atualiza música (200/404/409). |
| `DELETE /api/musicas/delete/{id}` | Sim | Exclui música (204/404). |
| `GET /api/musicas/findbyid/{id}` | Não | Busca música (200/404). |
| `GET /api/musicas/findbyname/{nome}` | Não | Pesquisa música por nome (200). |
| `GET /api/catalogos/findall?tipo=&q=` | Não | Consulta agregada do catálogo; alias legado `/api/itens`. |
| `GET /api/catalogos/findbyid/{id}` | Não | Busca item agregado por ID (200/404). |
| `POST /api/catalogos/save` | Sim | Cria item musical agregado (201/409); alias legado `/api/itens`. |
| `PUT /api/catalogos/update/{id}` | Sim | Atualiza campos comuns sem trocar o tipo (200/404/409). |
| `DELETE /api/catalogos/delete/{id}` | Sim | Exclui item agregado (204/404). |
| `POST /api/auth/cadastro` | Não | Cadastra usuário (201). Rota mantida porque é a rota pública da configuração de segurança. |
| `POST /api/auth/login` | Não | Autentica usuário e retorna token (200). |
| `GET /api/usuarios/findall?page=&size=&sort=` | Sim | Lista dados públicos sem senha/hash, paginado (200). |
| `GET /api/usuarios/findbyid/{id}` | Sim | Busca dados públicos por ID (200/404). |
| `PUT /api/usuarios/update/{id}` | Sim, dono | Atualiza nome/e-mail e, se fornecida, senha criptografada (200/400/404/409); 403 se não for a própria conta. Depois de trocar o e-mail, faça login de novo: o token guarda o e-mail antigo. |
| `DELETE /api/usuarios/delete/{id}` | Sim, dono | Exclui a própria conta (204/404); 403 para outra conta; 409 se ainda houver avaliações ou votos vinculados. |
| `GET /api/avaliacoes?itemId=` | Não | Lista avaliações mais recentes; filtro `itemId` opcional (200). |
| `GET /api/avaliacoes/{id}` | Não | Busca uma avaliação (200/404). |
| `POST /api/avaliacoes` | Sim | JSON `{ "texto", "itemId" }`; publica usando a identidade do token (201). |
| `PUT /api/avaliacoes/{id}` | Sim, autor | JSON `{ "texto" }`; atualiza (200), 403 se não for o autor. |
| `DELETE /api/avaliacoes/{id}` | Sim, autor | Exclui avaliação e votos associados (204), 403 se não for o autor. |
| `POST /api/avaliacoes/{id}/votos` | Sim | JSON `{ "util": true }` ou `false`; registra voto (201), duplicidade (409). |
| `DELETE /api/avaliacoes/{id}/votos` | Sim | Remove o próprio voto (204/404). |

Rotas protegidas recebem `Authorization: Bearer <token>`. As consultas `GET` de álbuns, artistas, bandas e músicas são públicas tanto com o prefixo `/api` quanto sem ele. Avaliação de exemplo: `POST /api/avaliacoes` com `{"texto":"Um disco marcante.","itemId":1}`. A resposta inclui autor, item e totais `votosUteis` e `votosNaoUteis`.

## Testes e documentação interativa

Os testes de integração usam banco H2 isolado e MockMvc. As coleções Postman separadas estão em `postman/RiffReview-*.postman_collection.json`. Importe a coleção do módulo e execute as requisições na ordem; altere `baseUrl` se a API não estiver em `http://localhost:8080`. Cadastro e login iniciais preenchem `token` automaticamente. Na coleção de usuário, o passo 12.1 faz login com o novo e-mail depois da atualização, para que a exclusão final use um token válido.

Com a aplicação ativa, abra `http://localhost:8080/swagger-ui.html` para a documentação interativa ou `http://localhost:8080/v3/api-docs` para OpenAPI JSON.
