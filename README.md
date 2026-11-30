# Zortéa Browser — projeto Android (código-fonte)

**Versão do projeto:** 1.0.0  |  **Application ID:** `br.com.zorteabrowser`  |  **minSdk:** 19 (Android 4.4 / KitKat)

Este pacote contém o projeto-fonte. **Não contém APK instalável.** O ambiente desta execução não possui Android SDK, Android Build Tools nem Gradle instalado; portanto não foi possível compilar nem validar a instalação na TV.

## Recursos implementados no código
- Interface em paisagem, com botões grandes e navegação por foco para controle remoto.
- Barra de endereço/pesquisa e WebView.
- Atalhos para Netflix, YouTube, Premiere e Pluto TV.
- Início, voltar, avançar, atualizar e tela de privacidade.
- Opção de transmissão que tenta abrir as configurações Wi‑Fi Display/Miracast do Android.
- Restrições de acesso a arquivos/conteúdo locais e geolocalização; bloqueio de esquemas de URL desconhecidos e cancelamento de erros TLS.
- Opção para apagar histórico, cache, formulários e cookies locais.

## Limitações que não podem ser eliminadas pelo navegador
- Android 4.4.2 é antigo e usa um WebView/TLS desatualizado. Netflix, YouTube e Premiere podem bloquear o navegador, não permitir login ou não reproduzir vídeo. **Não há garantia de reprodução**, mesmo que a página abra.
- O aplicativo não contorna DRM, Widevine, autenticação, bloqueios regionais ou requisitos oficiais dos serviços.
- A transmissão não é um receptor Chromecast/AirPlay. Só funcionará se a TV e o dispositivo emissor oferecerem um protocolo compatível; o botão apenas abre configurações disponíveis no firmware.
- As proteções do aplicativo não tornam Android 4.4.2 seguro para banco, pagamentos ou senhas importantes. Os próprios sites podem coletar dados e gravar cookies.
- Não foi realizado teste em uma Philco física nem com controle remoto real.

## Compilar o APK em um computador
Requisitos: Android Studio/Android SDK, JDK 17 e conexão para baixar o plugin Android Gradle.

1. Abra a pasta `ZorteaBrowser` no Android Studio.
2. Instale Android SDK Platform 35 e aceite as licenças.
3. Sincronize o Gradle.
4. Execute **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. O APK de debug normalmente aparece em `app/build/outputs/apk/debug/app-debug.apk`.
6. Antes de instalar, confirme que a TV é compatível com a arquitetura e com `minSdk 19`; instale primeiro para teste e não substitua aplicativos do sistema.

## Resultado da revisão estática
Foram executadas 10 verificações estáticas automatizadas sobre arquivos-fonte e manifesto. Isso verifica a presença de configurações e rotinas, mas **não equivale a compilar, executar ou testar streaming**. Consulte `RELATORIO-VERIFICACAO.txt`.
