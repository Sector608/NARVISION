# NARVISION

![NARVISION](assets/narvision.png)

Aplicativo Android de entretenimento, com interface para celular, tablet e TV.
Projeto independente de Sector608, derivado do [JOTV](https://github.com/LucasR0cha/JOTV-Android), de LucasR0cha e colaboradores.

## Download

[Baixar a versão de testes](https://github.com/Sector608/NARVISION/releases/latest) · [Histórico de alterações](CHANGELOG.md)

Esta é uma versão inicial para testes. Android 6.0 ou superior; compatibilidade depende do aparelho.
Para atualizar, instale sobre a versão anterior sem desinstalar. O Android solicita confirmação da instalação.

## Recursos

- Catálogos, busca, detalhes e trailers.
- Add-ons configuráveis, seleção de fontes e reprodução.
- Favoritos, histórico e continuidade de reprodução.
- Perfis e controle parental básico por classificação e PIN, ainda em evolução.
- Interface por toque ou controle remoto e consulta de atualizações do NARVISION.

O aplicativo não fornece filmes, séries, listas de canais ou add-ons de terceiros pré-configurados.
Use somente conteúdos e serviços aos quais você tenha acesso autorizado.

## Compilação

Requer JDK 17 ou superior compatível, Android SDK 35 e Build Tools 34.0.0.
Use o Gradle Wrapper: `./gradlew :app:assembleDebug` (Windows: `gradlew.bat`).
A chave TMDB não acompanha os fontes. Para uma compilação própria, configure sua chave em arquivo local ignorado conforme `tools/build_private.py`, ou informe-a nas configurações do aplicativo.
Não envie chaves, tokens ou arquivos de assinatura ao repositório.

## Desenvolvimento

Desenvolvido com assistência do **Codex, da OpenAI**, em um fluxo de *vibe coding*.
O projeto é mantido por **Sector608**. Esse crédito descreve o uso da ferramenta de IA; não representa participação oficial ou endosso da OpenAI.

## Créditos e licenças

O código original do JOTV é Apache 2.0; sua licença e autoria estão preservadas em [LICENSE](LICENSE) e [NOTICE](NOTICE).
O conjunto distribuído inclui NewPipeExtractor (GPLv3 ou posterior), Rhino (MPL 2.0) e outros componentes com termos próprios.
Consulte [os avisos de terceiros](THIRD_PARTY_NOTICES.md) e os textos em `licenses/`.
Os fontes correspondentes dos componentes copyleft acompanham a Release. A licença Apache não substitui as licenças desses componentes.

This product uses the TMDB API but is not endorsed or certified by TMDB.
Sem vínculo oficial ou endosso do projeto JOTV ou dos serviços integrados.
