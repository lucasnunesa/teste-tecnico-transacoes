# Teste Técnico — Gerenciador de Transações (Itaú)

Visão geral
----------
Aplicação Spring Boot para gerenciamento de transações financeiras e cálculo de estatísticas em tempo real para os últimos 60 segundos. O projeto foi implementado para reproduzir o cenário do teste técnico do Itaú: receber transações, calcular estatísticas e limpar o conjunto de dados.

Além da lógica principal, o projeto foi evoluído com observabilidade, logs úteis para diagnóstico e tratamento estruturado de erros, permitindo melhor monitoramento em produção e depuração durante o desenvolvimento.

Stack
-----
- Java 21
- Spring Boot 4.1.x
- Spring Web MVC
- Spring Data JPA
- Spring Boot Actuator
- Micrometer
- H2 (em memória)
- Maven
- JUnit 5

Status atual
------------
- Endpoints implementados: POST /transacao, DELETE /transacao, GET /estatistica
- Healthcheck e métricas expostos via Spring Boot Actuator: /actuator/health e /actuator/metrics
- Validações implementadas no serviço
- Persistência em H2 via JPA
- Logs com requestId, duração de requisições e métricas de desempenho
- Tratamento de erros com códigos HTTP apropriados
- Testes unitários cobrindo validação, estatísticas e limpeza

Estrutura de diretórios (principal)
-----------------------------------
- src/main/java/nunes/dev/teste_tecnico_transacoes
  - config/        (RequestIdFilter)
  - controller/    (TransacaoController, EstatisticaController)
  - service/       (TransacaoService)
  - repository/    (TransacaoRepository)
  - model/         (Transacao)
  - dto/           (TransacaoRequestDTO, EstatisticaDTO)
  - exception/     (TransacaoException)
- src/main/resources
  - application.properties
  - schema.sql
- src/test/java/...  (testes unitários)

Requisitos do projeto
---------------------
A aplicação deve seguir o comportamento especificado pelo enunciado do desafio, incluindo:

- Receber transações em JSON com campos valor e dataHora
- Validar dados de entrada
- Rejeitar transações inválidas com status correto
- Calcular estatísticas dos últimos 60 segundos
- Expor endpoints esperados
- Manter regras de negócio bem definidas

2.2. Endpoints da API
---------------------
A seguir serão especificados os endpoints que devem estar presentes na sua API e a funcionalidade esperada de cada um deles.

2.2.1. Receber Transações: POST /transacao
Este é o endpoint que irá receber as transações. Cada transação consiste de um valor e uma dataHora de quando ela aconteceu:

{
    "valor": 123.45,
    "dataHora": "2020-08-07T12:34:56.789-03:00"
}

Os campos no JSON acima significam o seguinte:

Campo | Significado | Obrigatório?
valor | Valor em decimal com ponto flutuante da transação | Sim
dataHora | Data/Hora no padrão ISO 8601 em que a transação aconteceu | Sim

A API só aceitará transações que:
- Tenham os campos valor e dataHora preenchidos
- A transação NÃO DEVE acontecer no futuro
- A transação DEVE ter acontecido a qualquer momento no passado
- A transação NÃO DEVE ter valor negativo
- A transação DEVE ter valor igual ou maior que 0 (zero)

Como resposta, espera-se que este endpoint responda com:
- 201 Created sem nenhum corpo
  - A transação foi aceita (validada, válida e registrada)
- 422 Unprocessable Entity sem nenhum corpo
  - A transação não foi aceita por qualquer motivo (1 ou mais critérios de aceite não atendidos)
- 400 Bad Request sem nenhum corpo
  - A API não compreendeu a requisição do cliente (por exemplo, JSON inválido)

2.2.3. Calcular Estatísticas: GET /estatistica
Este endpoint deve retornar estatísticas das transações que aconteceram nos últimos 60 segundos (1 minuto). As estatísticas calculadas são:

{
    "count": 10,
    "sum": 1234.56,
    "avg": 123.456,
    "min": 12.34,
    "max": 123.56
}

Os campos significam:

Campo | Significado | Obrigatório?
count | Quantidade de transações nos últimos 60 segundos | Sim
sum | Soma total do valor transacionado nos últimos 60 segundos | Sim
avg | Média do valor transacionado nos últimos 60 segundos | Sim
min | Menor valor transacionado nos últimos 60 segundos | Sim
max | Maior valor transacionado nos últimos 60 segundos | Sim

Endpoints implementados
-----------------------
Base URL: http://localhost:8080

1) POST /transacao
- Descrição: adiciona uma nova transação.
- Request body (JSON):
  {
    "valor": 100.50,
    "dataHora": "2026-08-17T23:50:00Z"
  }
- Respostas:
  - 201 Created — transação criada com sucesso
  - 400 Bad Request — requisição malformada ou campos nulos
  - 422 Unprocessable Entity — falha de validação (valor <= 0 ou data futura)

2) DELETE /transacao
- Descrição: remove todas as transações armazenadas.
- Resposta:
  - 200 OK — transações removidas com sucesso

3) GET /estatistica
- Descrição: retorna estatísticas calculadas sobre as transações dos últimos 60 segundos.
- Resposta (200 OK — JSON):
  {
    "soma": 100.50,
    "min": 100.50,
    "max": 100.50,
    "media": 100.50,
    "quantidade": 1
  }
- Se não houver transações nos últimos 60 segundos, todos os campos numéricos retornam 0.00 e quantidade = 0.

Validações de negócio
---------------------
- valor:
  - Não pode ser nulo -> 400 Bad Request
  - Deve ser maior que zero (> 0) -> 422 Unprocessable Entity
- dataHora:
  - Não pode ser nula -> 400 Bad Request
  - Não pode ser futura (dataHora > now) -> 422 Unprocessable Entity

Observações:
- A aplicação diferencia entre erro de requisição (400) e erro de validação do domínio (422).
- A lógica atual aceita transações em qualquer momento do passado e não rejeita automaticamente registros muito antigos que já saíram da janela de 60 segundos.

Formato e serialização
----------------------
- JSON via Jackson (padrão Spring Boot)
- OffsetDateTime serializado em ISO-8601 com timezone
- BigDecimal enviado como número JSON
- Persistência com scale 2

Exemplos de uso (curl)
----------------------
Criar transação:
curl -v -X POST -H "Content-Type: application/json" -d '{"valor":100.50,"dataHora":"2026-08-17T23:50:00Z"}' http://localhost:8080/transacao

Apagar todas:
curl -v -X DELETE http://localhost:8080/transacao

Obter estatísticas:
curl -v http://localhost:8080/estatistica

Observabilidade
---------------
A aplicação expõe endpoints do Spring Boot Actuator para monitoramento e verificação de saúde:

- GET /actuator/health
- GET /actuator/metrics

Esses endpoints são úteis para checar se a aplicação está disponível e para ver métricas como:
- tempo médio das requisições
- contagem por endpoint e status
- tempo de execução da operação de estatística

Além disso, foi adicionado um filtro de requisição (`RequestIdFilter`) que:
- gera um identificador único por requisição
- registra método HTTP, rota e status final
- mede a duração total da requisição em milissegundos
- adiciona o cabeçalho `X-Request-Id` na resposta

Isso facilita diagnóstico em produção e correlação entre logs de diferentes pontos da aplicação.

Logs
----
Os logs foram implementados para serem úteis no dia a dia sem poluir o console. Os principais pontos registrados são:

- Requisição concluída com requestId, método, endpoint, status e duração
- Transação aceita e persistida com valor e dataHora
- Transação rejeitada por validação com motivo e status HTTP
- Cálculo de estatísticas com count, sum, avg, min e max
- Erros inesperados de processamento

Níveis de log:
- INFO: eventos importantes e monitoráveis
- WARN: validações e rejeições esperadas
- ERROR: falhas reais de processamento

Tratamento de erros
-------------------
A aplicação usa `TransacaoException` para separar claramente regras de domínio e erros de requisição. A estratégia atual é:

- 400 Bad Request: dados ausentes ou malformados, como JSON inválido ou campo nulo
- 422 Unprocessable Entity: regras de negócio não atendidas, como valor zero ou negativo, ou data futura
- 201 Created: sucesso de persistência

Esse comportamento permite distinguir de forma objetiva entre um erro de sintaxe do payload e uma falha semântica de domínio.

Testes
------
- Testes unitários com JUnit 5: `mvn test`
- Arquivo principal de testes: `src/test/java/nunes/dev/teste_tecnico_transacoes/TransacaoServiceUnitTests.java`
- Cobertura atual:
  - validação de valor nulo
  - valor zero ou negativo
  - data futura
  - persistência de transação válida
  - cálculo de estatísticas
  - limpeza de todas as transações
  - retorno de zero quando não há registros

Banco de dados
---------------
- H2 in-memory configurado em `src/main/resources/application.properties`
- `schema.sql` contém a DDL para criar a tabela `transacao` com colunas id (BIGINT), valor (DECIMAL(19,2)) e data_hora (TIMESTAMP WITH TIME ZONE)
- Como é in-memory, os dados não persistem entre reinícios; é adequado para desenvolvimento e testes

Como construir e executar
------------------------
Requisitos locais:
- JDK 21
- Maven 3.8+

Passos:
1. Buildar:
   mvn clean package

2. Executar em desenvolvimento:
   mvn spring-boot:run
   ou
   java -jar target/teste-tecnico-transacoes-0.0.1-SNAPSHOT.jar

3. Acessar H2 Console (dev):
   http://localhost:8080/h2-console
   JDBC URL: jdbc:h2:mem:testdb

4. Verificar saúde e métricas:
   - http://localhost:8080/actuator/health
   - http://localhost:8080/actuator/metrics

Decisões de implementação importantes
-------------------------------------
- Estatísticas: atualmente calculadas consultando o banco por transações com dataHora > now - 60s. Essa abordagem é simples e funcional, porém tem limitação de performance em alta carga.
- Persistência de todas as transações: o sistema armazena transações mesmo fora da janela de 60 segundos para permitir auditoria e inspeção histórica.
- Observabilidade: o filtro de requisições e os timers do Micrometer permitem medir o tempo de execução de operações críticas sem depender de dashboard externo.

Melhorias sugeridas / próximos passos
-------------------------------------
- Implementar estratégia em memória (ring buffer com 60 slots) para estatísticas em O(1)
- Adicionar métricas por endpoint e por status HTTP
- Adicionar validações de payload com Bean Validation
- Adicionar testes de integração (MockMvc) e testes de contrato
- Dockerfile e CI para build/test/deploy automatizado
- Considerar normalização para UTC e tratamento mais robusto de timezone

Observações finais
------------------
- As regras de validação e os códigos HTTP foram implementados conforme especificado no enunciado.
- A aplicação foi evoluída com foco em diagnóstico, observabilidade e qualidade operacional, sem perder a aderência ao requisito técnico original.
- Se desejar alterar o comportamento (por exemplo, rejeitar transações muito antigas em vez de aceitá-las), é possível adaptar a lógica com baixo impacto.

Contato / autor
---------------
Projeto gerado em ambiente de teste técnico. Para dúvidas ou alterações, comentar aqui com os requisitos desejados.

-- Fim do README --
