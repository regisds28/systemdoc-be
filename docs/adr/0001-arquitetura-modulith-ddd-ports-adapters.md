# ADR-0001: Monolito modular com Spring Modulith e arquitetura seletiva

- Status: Aceito
- Data: 2026-03-11

## Contexto

O projeto precisa sustentar um fluxo de documentos com responsabilidades distintas, mas ainda pequeno o bastante para permanecer em um unico deployable. O objetivo arquitetural e ganhar separacao de contexto, encapsulamento e testabilidade sem assumir o custo operacional de microservicos.

Tambem havia uma necessidade pratica de tratar leitura e escrita com niveis diferentes de complexidade: alguns modulos exigem mais rigor arquitetural, enquanto outros ainda se beneficiam de uma estrutura mais direta.

## Decisao

### 1. Adotar monolito modular com Spring Modulith

Os contextos de negocio do sistema ficam separados em modulos sob o mesmo processo:

- `documento`
- `tramitacao`
- `assinatura`
- `unidade`
- `leitura`

Quando necessario, os modulos declaram explicitamente suas dependencias por meio de `@ApplicationModule`.

### 2. Manter contratos publicos explicitos entre modulos

As colaboracoes entre modulos nao devem acessar detalhes internos de implementacao.

Contratos publicos relevantes no estado atual:

- `documento::api` para operacoes de escrita consumidas por `assinatura` e `tramitacao`
- pacote raiz de `leitura` para consultas consumidas por `documento`

Adapters tecnicos, repositorios e detalhes de persistencia permanecem internos aos respectivos modulos.

### 3. Aplicar estilos arquiteturais de forma seletiva por modulo

Nem todos os modulos precisam do mesmo grau de formalismo. O codigo atual fica padronizado da seguinte forma:

- `documento` e `tramitacao`: Ports and Adapters, com casos de uso separados por operacao
- `assinatura` e `unidade`: estrutura em camadas mais simples, mantendo separacao entre HTTP, aplicacao e dominio
- `leitura`: modulo de consulta com APIs publicas e implementacoes internas baseadas em SQL dedicado

Essa decisao evita forcar uma estrutura unica para todo o sistema e concentra o rigor arquitetural onde a complexidade realmente existe.

### 4. Tratar o modulo `leitura` como read model dedicado

As consultas por unidade nao ficam espalhadas pelos modulos de escrita nem reutilizam automaticamente o mesmo modelo transacional.

O modulo `leitura` concentra:

- contratos de consulta orientados ao consumo da API
- consultas SQL especificas para area de trabalho, arquivados, pendentes de recebimento e enviados
- implementacoes internas isoladas em `leitura/internal/*`

### 5. Manter preocupacoes HTTP locais a cada modulo

Controllers, DTOs e traducao de erros HTTP permanecem junto do modulo que atende cada caso de uso.

Padrao adotado:

- `@RestController` por modulo
- `@RestControllerAdvice` por modulo
- respostas de erro usando `ProblemDetail`

## Consequencias

Positivas:

- limites de negocio ficam claros sem fragmentar o deploy
- dependencia entre modulos passa a ser intencional e visivel
- `documento` e `tramitacao` evoluem com baixo acoplamento a framework e persistencia
- o read model pode otimizar consultas sem contaminar a modelagem transacional

Trade-offs:

- o projeto passa a conviver com mais de um estilo interno, exigindo disciplina de equipe
- parte da padronizacao precisa ser sustentada por revisao de codigo, nao apenas por convencao de pastas
- o modulo `leitura` adiciona uma camada a mais de colaboracao interna

## Alternativas consideradas

- um unico modulo em camadas para toda a aplicacao
- migrar todos os modulos imediatamente para a mesma estrutura hexagonal
- separar leitura e escrita apenas em repositorios dentro do mesmo modulo

Essas opcoes foram descartadas por aumentarem acoplamento, sacrificarem clareza de contexto ou adicionarem custo estrutural antes da hora.
