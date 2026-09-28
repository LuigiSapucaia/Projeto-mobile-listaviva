# SETUP.md — Como abrir este projeto no Android Studio e publicar no GitHub

Este arquivo é um complemento técnico ao `README.md`. Ele existe porque o
projeto foi gerado fora do Android Studio (via especificação assistida por
IA, documentada no `DIARIO-IA_ListaViva.docx`), então alguns passos manuais
são necessários na primeira abertura.

## 1. O que já está pronto neste .zip

- Todo o código-fonte Kotlin (camadas `core`, `domain`, `data`, `presentation`, `ui`), já com as correções encontradas ao longo do desenvolvimento (ver Diário de IA).
- Configuração completa do Gradle (`build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`).
- Recursos Android (`AndroidManifest.xml`, `strings.xml`, tema, ícone adaptativo em vetor).
- ~45 testes (unitários em `app/src/test`, instrumentados em `app/src/androidTest`).
- `.gitignore` já configurado para nunca commitar segredos.

## 2. O que NÃO está incluído (e por quê)

| Item | Por que falta | O que fazer |
|---|---|---|
| `gradle/wrapper/gradle-wrapper.jar` | É um binário; este ambiente não tem acesso à internet para baixá-lo | O Android Studio gera isso sozinho ao abrir o projeto (ele detecta a ausência e oferece para criar o wrapper). Alternativamente, rode `gradle wrapper` localmente se tiver o Gradle instalado. |
| `app/google-services.json` | Contém identificadores do SEU projeto Firebase — teria que ser gerado por você no console do Firebase | Ver seção 4 abaixo. |
| Keystore de assinatura de release | Segredo pessoal, nunca deve ir para um repositório | Gere o seu com o próprio Android Studio (Build > Generate Signed Bundle/APK). |
| Screenshots reais no README | Só existem depois do app rodando | Tire as suas depois do primeiro build bem-sucedido. |

## 3. Passo a passo: abrir no Android Studio

1. Descompacte o `.zip` em uma pasta (ex.: `ListaViva/`).
2. Abra o Android Studio → **Open** → selecione a pasta `ListaViva/`.
3. O Android Studio vai detectar que falta o `gradle-wrapper.jar` e oferecer para recriá-lo — aceite. Se ele não oferecer automaticamente, vá em **File > Sync Project with Gradle Files**.
4. Ele também vai sugerir atualizar `agp`/`kotlin`/`compileSdk` no `libs.versions.toml` se houver versões mais novas disponíveis no dia em que você abrir — **aceite as sugestões dele**, são mais confiáveis do que os números fixados aqui (ver nota da Fase 7 da especificação).
5. Aguarde a sincronização do Gradle terminar (pode levar alguns minutos na primeira vez, pois ele baixa todas as dependências).

Neste ponto, o projeto **ainda não compila**, porque falta o `google-services.json` (passo 4).

## 4. Configurando o Firebase (obrigatório para compilar)

1. Acesse [console.firebase.google.com](https://console.firebase.google.com/) e crie um projeto nomeado como preferir.
2. Adicione um app **Android**, usando exatamente `br.edu.unasp.listaviva` como *package name* (é o `applicationId` já configurado em `app/build.gradle.kts`) — **se você mudar esse nome, precisa mudar em ambos os lugares**.
3. Baixe o arquivo `google-services.json` gerado e coloque-o em `app/google-services.json` (mesmo nível de `app/build.gradle.kts`). Ele já está no `.gitignore`, então não será commitado por engano.
4. No console do Firebase, vá em **Authentication > Sign-in method** e ative:
   - **E-mail/senha**
   - **Google**
5. Para o login com Google funcionar, você também precisa registrar o **SHA-1** do seu certificado de depuração:
   ```bash
   ./gradlew signingReport
   ```
   Copie o SHA-1 da variante `debug` e cole em **Configurações do projeto > Seus apps > Adicionar impressão digital** no console do Firebase.
6. Ainda no console (ou no Google Cloud Console associado), copie o **Web client ID** (tipo "Web application" nas credenciais OAuth 2.0) e cole em `GoogleSignInHelper.kt`:
   ```kotlin
   // app/src/main/java/br/edu/unasp/listaviva/presentation/auth/GoogleSignInHelper.kt
   private const val WEB_CLIENT_ID = "SEU_WEB_CLIENT_ID_AQUI.apps.googleusercontent.com"
   ```
7. Antes de gerar um APK/AAB de release, repita o passo 5 com o SHA-1 do seu keystore de release (senão o login Google falha só em produção, mesmo funcionando em debug).

## 5. Ajustando o e-mail de contato da API

Em `app/build.gradle.kts`, troque o e-mail de exemplo pelo seu, como pede a
documentação da Open Food Facts (Fase 6/9 da especificação):

```kotlin
buildConfigField(
    "String",
    "PRODUCT_API_USER_AGENT",
    "\"ListaViva/1.0 (seu-email-de-verdade@exemplo.com)\""
)
```

## 6. Rodando o app e os testes

```bash
# Compilar e instalar no emulador/aparelho conectado
./gradlew installDebug

# Testes unitários (rápidos, sem emulador)
./gradlew test

# Testes instrumentados (Room, Compose, navegação — precisa de emulador/aparelho)
./gradlew connectedAndroidTest
```

**Use um emulador com Google Play** (não a imagem "Google APIs" genérica) —
senão o login com Google não funciona. No AVD Manager, escolha uma imagem
de sistema marcada com o ícone do Play Store.

## 7. Publicando no GitHub

```bash
cd ListaViva
git init
git add .
git commit -m "Projeto inicial: especificação, arquitetura e implementação (Fases 1-20)"
git branch -M main
git remote add origin https://github.com/SEU_USUARIO/SEU_REPOSITORIO.git
git push -u origin main
```

Antes do primeiro commit, **confira duas vezes** que `git status` não lista
`app/google-services.json` nem nenhum arquivo `.jks`/`.keystore` — o
`.gitignore` já está configurado para isso, mas vale conferir manualmente
antes do primeiro push, já que segredos commitados por engano continuam no
histórico do Git mesmo depois de removidos num commit seguinte.

## 8. Itens do checklist da disciplina que só existem depois destes passos

Conforme a auditoria final da Fase 20 da especificação, dois itens do
checklist da disciplina só podem ser produzidos dentro de um ambiente
Android real, e por isso não vinham prontos neste `.zip`:

- **Ícone em alta resolução**: um ícone inicial em vetor XML já está incluído (`res/drawable/ic_launcher_foreground.xml` e `ic_launcher_background.xml`); troque pelos seus assets finais se quiser um visual diferente.
- **APK/AAB assinado**: gere via **Build > Generate Signed Bundle / APK** no Android Studio, depois de criar seu keystore de release.

## 9. Onde estão as decisões documentadas

Se algo neste projeto parecer uma escolha estranha à primeira vista (por
que Farmácia não busca produtos por API, por que `ListDao` não usa
`@Upsert`, por que existe um `NetworkMonitorContract`), a explicação está
registrada em um destes três lugares, verificáveis:

1. `README.md` (seções 6 a 9) — decisões de arquitetura e API.
2. `Relatorio_Tecnico_ListaViva.docx` — justificativa técnica completa.
3. `DIARIO-IA_ListaViva.docx` — o histórico real de decisões, correções e reversões de escopo ao longo do desenvolvimento.
