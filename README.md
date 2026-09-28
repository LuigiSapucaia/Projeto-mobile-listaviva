# ListaViva

Aplicativo Android para criação e gerenciamento de listas personalizadas, desenvolvido como Trabalho Final da disciplina de Programação Mobile — UNASP-SP, 2026/2.

---

## 1. Descrição

O ListaViva é uma plataforma de listas com checklist, organizadas por categorias, com progresso visível e suporte a diferentes contextos de uso: Mercado, Farmácia e Produtos de cabelo. Cada usuário autentica-se com sua própria conta e mantém suas listas isoladas das de outros usuários.

## 2. Problema

Listas do dia a dia (mercado, remédios, itens de cuidado pessoal) costumam ficar espalhadas entre papel, notas soltas e aplicativos genéricos que não se adaptam ao contexto de cada tipo de lista — uma lista de mercado precisa de quantidade e categoria; uma lista de farmácia se beneficia de um campo de observação; nenhuma delas é bem servida por um app único e genérico de "notas".

## 3. Solução

Um app onde o **tipo da lista** (Mercado, Farmácia, Cabelo) determina automaticamente suas categorias padrão e os campos disponíveis ao adicionar um item, mantendo uma única experiência consistente, com persistência local, autenticação própria e busca de produtos reais para listas de Mercado.

## 4. Funcionalidades

- Cadastro e login por e-mail/senha e por conta Google;
- Perfil próprio por usuário, com escolha de tipos de interesse no primeiro acesso;
- Criação, edição e exclusão de listas dos tipos Mercado, Farmácia e Produtos de cabelo;
- Categorias padrão automáticas por tipo de lista, além de categorias personalizadas;
- Adição, edição, exclusão e conclusão de itens, com quantidade e categoria;
- Barra de progresso da lista (itens concluídos / total);
- Busca de produtos reais (Open Food Facts) ao adicionar itens em listas de Mercado, com entrada manual sempre disponível;
- Estados de carregamento, lista vazia e erro em todas as telas que dependem de dados;
- Funcionamento completo offline, exceto login/cadastro e a busca de produtos.

## 5. Tecnologias

| Categoria | Tecnologia |
|---|---|
| Linguagem | Kotlin |
| UI | Jetpack Compose + Material Design 3 |
| Arquitetura | MVVM + camada de domínio (Clean Architecture enxuta) |
| Persistência | Room |
| Rede | Ktor Client + corrotinas |
| Injeção de dependência | Koin |
| Autenticação | Firebase Authentication (e-mail/senha e Google, via Credential Manager) |
| Navegação | Navigation Compose (rotas tipadas) |
| Testes | JUnit4, kotlinx-coroutines-test, Room em memória, Ktor MockEngine, Compose UI Testing |

## 6. Arquitetura

O projeto segue MVVM com uma camada de domínio explícita, dividida em três grandes pacotes:

```text
presentation/   Compose (telas), ViewModel, UiState — depende de domain
domain/         Models, interfaces de Repository, UseCases, catálogo de tipos — não depende de nada
data/           Room, Ktor, Firebase, Repositories (implementações) — depende de domain
```

A regra de dependência é verificável: nenhum arquivo em `presentation` ou `domain` importa `androidx.room`, `io.ktor` ou `com.google.firebase`. Toda regra de negócio (validações, agrupamento de itens, criação de categorias padrão) vive em `domain/usecase`, nunca em ViewModels ou Composables.

Novos tipos de lista são adicionados através do `ListTypeRegistry` (uma entrada de configuração), sem exigir alteração em DAOs, Repositories ou telas existentes.

## 7. Banco de dados

**Room**, com 5 tabelas: `users`, `user_preferred_types`, `lists`, `categories`, `items`.

**Por que Room, e não Firestore ou apenas DataStore:** o app tem relações reais entre entidades (usuário → listas → categorias → itens), que dependem de chaves estrangeiras, exclusão em cascata e um índice único — exatamente o que Room resolve nativamente sobre SQLite. DataStore serve para preferências simples (chave-valor), não para dados relacionais; Firestore exigiria conectividade constante, o que quebraria o requisito de funcionamento offline.

O Firebase Authentication cuida **apenas** da autenticação; todos os dados de listas, categorias, itens e perfil residem no Room, no aparelho do usuário.

## 8. API externa

**Open Food Facts** (via o serviço de busca Search-a-licious), usada exclusivamente para sugerir produtos ao adicionar itens em listas do tipo Mercado.

- Endpoint: `GET https://search.openfoodfacts.org/search`
- Sem chave de API, gratuita, identificada por um `User-Agent` próprio do app.
- Farmácia e Produtos de cabelo usam apenas entrada manual — decisão de escopo registrada no Diário de IA, pela ausência de uma API brasileira de medicamentos gratuita e estável, e pela baixa qualidade dos dados testados para produtos de cabelo.

## 9. Requisitos

- Android Studio (versão atual recomendada pelo próprio IDE);
- JDK 17;
- Um emulador ou aparelho com Google Play Services (necessário para o login com Google);
- Conexão com a internet para login/cadastro e para a busca de produtos do Mercado.

## 10. Instalação

1. Clone o repositório.
2. Abra o projeto no Android Studio e aguarde a sincronização do Gradle.
3. Crie um projeto no [console do Firebase](https://console.firebase.google.com/), registre um app Android com o `applicationId` do projeto (`br.edu.unasp.listaviva`) e baixe o arquivo `google-services.json`, colocando-o em `app/google-services.json`.
4. No console do Firebase, ative os provedores **E-mail/senha** e **Google** em Authentication.
5. Rode `./gradlew signingReport` e registre o SHA-1 de debug exibido no console do Firebase (necessário para o login Google funcionar).
6. Em `app/build.gradle.kts`, ajuste `PRODUCT_API_USER_AGENT` para incluir seu e-mail de contato.

## 11. Execução

Rode o app diretamente pelo Android Studio (`Run ▶`) em um emulador com Google Play, ou instale o APK gerado (ver item 16) em um aparelho físico com Google Play Services.

## 12. Screenshots

*(a preencher com capturas de tela reais do app finalizado: Splash, Login, Minhas listas, Lista com itens, sheet de novo item, Categorias, Perfil)*

## 13. Estrutura do projeto

```text
app/src/main/java/br/edu/unasp/listaviva/
 ├── core/            AppResult, AppError, NetworkMonitor
 ├── di/              Módulos do Koin
 ├── domain/          Models, interfaces de Repository, UseCases, ListTypeRegistry
 ├── data/
 │    ├── local/       Entities, DAOs, AppDatabase, Converters (Room)
 │    ├── remote/      HttpClient, ApiService, DTOs (Ktor)
 │    ├── auth/        FirebaseAuthDataSource
 │    ├── mapper/      Entity/DTO ↔ Model de domínio
 │    └── repository/  Implementações dos Repositories
 ├── presentation/
 │    ├── navigation/  Route, NavHost, Scaffolds
 │    ├── components/  Componentes reutilizáveis (ItemRow, ProgressBar, etc.)
 │    ├── error/        Tradução de AppError para mensagens em pt-BR
 │    └── {splash,auth,onboarding,lists,items,categories,profile}/
 └── ui/theme/         Color, Type, Shape, Theme (Design System)
```

## 14. Testes

O projeto possui testes unitários (JVM, sem necessidade de emulador) e testes de integração/UI (instrumentados, com emulador), organizados por camada, com a matriz completa de rastreabilidade requisito → teste documentada no relatório técnico.

```bash
./gradlew test                  # testes unitários
./gradlew connectedAndroidTest  # testes instrumentados (Room, Compose, navegação)
```

## 15. APK/AAB

*(a preencher: caminho do APK/AAB assinado gerado — `app/release/app-release.apk` — e instruções de instalação, se aplicável)*

## 16. Observações

- O app utiliza dados públicos da [Open Food Facts](https://world.openfoodfacts.org), um banco de dados colaborativo aberto.
- O uso de IA no desenvolvimento deste projeto está documentado integralmente no `DIARIO_DE_IA.md`, incluindo prompts, decisões técnicas e mudanças de escopo ao longo do desenvolvimento.
- Farmácia e Produtos de cabelo funcionam com entrada manual de itens, sem busca de produtos — decisão de escopo justificada na seção 8 e no relatório técnico.
