<p align="center"><img src="assets/narvision-logo.svg" alt="NARVISION" width="480"></p>

<p align="center"><strong>Seu universo de entretenimento.</strong><br>Uma experiência Android para celular, tablet e TV.</p>

<p align="center"><a href="https://github.com/Sector608/NARVISION/releases/latest"><strong>Baixar para Android</strong></a> · <a href="https://github.com/Sector608/NARVISION/blob/main/CHANGELOG.md">Histórico de alterações</a> · <a href="#compilacao">Compilar o projeto</a></p>

## Na tela grande

Menu lateral, navegação pelo controle remoto e espaço para explorar o catálogo.

<img src="assets/tv-inicio.png" alt="Captura real do NARVISION na TV com o menu lateral expandido" width="100%">

*Capturas reais fornecidas pelo proprietário, usando o tema padrão. Catálogos, imagens e disponibilidade variam conforme os serviços e addons configurados.*

## No seu celular

Navegação por toque, retomada de reprodução e calendário em uma interface adaptada à tela menor.

<table><tr><th>Início e continuidade</th><th>Calendário mensal</th></tr><tr><td width="50%" align="center"><img src="assets/celular-inicio.png" alt="Tela inicial real do aplicativo no celular" width="330"></td><td width="50%" align="center"><img src="assets/celular-calendario.png" alt="Calendário mensal real no celular" width="330"></td></tr></table>

## Explore e acompanhe

Encontre títulos com filtros e acompanhe os lançamentos no calendário.

<table><tr><th>Descobrir na TV</th><th>Calendário na TV</th></tr><tr><td width="50%"><a href="assets/tv-descobrir.png"><img src="assets/tv-descobrir.png" alt="Catálogo Descobrir na TV, com filtros de filmes" width="100%"></a></td><td width="50%"><a href="assets/tv-calendario.png"><img src="assets/tv-calendario.png" alt="Calendário mensal na TV" width="100%"></a></td></tr></table>

## O que você encontra

- Catálogos, busca, detalhes e trailers.
- Addons configuráveis, seleção de fontes e reprodução.
- Favoritos, histórico e retomada de onde parou.
- Calendário para acompanhar lançamentos.
- Perfis e controle parental básico por classificação e PIN, ainda em evolução.
- Pulo automático de abertura e encerramento: opções independentes, desligadas por padrão e dependentes dos trechos identificados.
- Temas e consulta de atualizações do NARVISION.

### Também tem Cyberpunk Neon

Um tema opcional com fundos azul-escuros, seleção magenta, foco ciano e detalhes geométricos. Ative em **Configurações → Aparência → Tema**. As capturas desta página mostram o tema padrão; os demais temas continuam disponíveis.

## Instalação e atualização

Baixe a **APK** na [Release mais recente](https://github.com/Sector608/NARVISION/releases/latest). Os anexos de fontes de bibliotecas e checksums não precisam ser instalados.

Para atualizar, instale sobre a versão anterior, **sem desinstalar**. O Android solicita confirmação da instalação. Android 6.0 ou superior; compatibilidade depende do aparelho. Projeto em fase de testes.

O aplicativo não fornece filmes, séries, listas de canais ou addons de terceiros pré-configurados. Use somente conteúdos e serviços aos quais você tenha acesso autorizado. Os títulos exibidos nas capturas são exemplos da interface, não uma oferta de conteúdo pelo projeto.

<a id="compilacao"></a>

## Compilação

Requer JDK 17 ou superior compatível, Android SDK 35 e Build Tools 34.0.0.

Use o Gradle Wrapper: `./gradlew :app:assembleDebug` (Windows: `gradlew.bat`).

A chave TMDB não acompanha os fontes. Para uma compilação própria, configure sua chave em arquivo local ignorado conforme [tools/build_private.py](https://github.com/Sector608/NARVISION/blob/main/tools/build_private.py), ou informe-a nas configurações do aplicativo. Não envie chaves, tokens ou arquivos de assinatura ao repositório.

## Desenvolvimento

Projeto independente de **Sector608**, derivado do [JOTV](https://github.com/LucasR0cha/JOTV-Android), de LucasR0cha e colaboradores.

Desenvolvido com assistência do **Codex, da OpenAI**, em um fluxo de *vibe coding*. Esse crédito descreve o uso da ferramenta de IA; não representa participação oficial ou endosso da OpenAI.

## Créditos e licenças

O código original do JOTV é Apache 2.0; licença e autoria preservadas em [LICENSE](https://github.com/Sector608/NARVISION/blob/main/LICENSE) e [NOTICE](https://github.com/Sector608/NARVISION/blob/main/NOTICE).

O conjunto distribuído inclui NewPipeExtractor (GPLv3 ou posterior), Rhino (MPL 2.0) e outros componentes com termos próprios. Consulte [os avisos de terceiros](https://github.com/Sector608/NARVISION/blob/main/THIRD_PARTY_NOTICES.md) e os textos em `licenses/`. Os fontes correspondentes dos componentes copyleft acompanham a Release. A licença Apache não substitui as licenças desses componentes.

This product uses the TMDB API but is not endorsed or certified by TMDB.

Sem vínculo oficial ou endosso do projeto JOTV ou dos serviços integrados.
