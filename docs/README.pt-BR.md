# Galaxy Shutter Mute Manager

<img src="../design/launcher.svg" width="96" alt="App icon">

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [**Português (Brasil)**](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

O Galaxy Shutter Mute Manager usa o Shizuku para ajudar a instalar, atualizar e conceder as permissões necessárias ao aplicativo [Galaxy Shutter Mute](https://github.com/OneUI-Mods/galaxy-shutter-mute).

## Obter ou atualizar o Manager

Você pode instalar ou atualizar para a versão mais recente pelo [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) ou baixando o APK de lançamento assinado em [GitHub Releases](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/releases).

## Requisitos

- Um dispositivo Samsung Galaxy com Android 8.0 ou superior (apenas `arm64-v8a`, `minSdk 26`, `targetSdk 37`).
- [Shizuku](https://shizuku.rikka.app/) (v11 ou superior) em execução e com acesso concedido ao Manager.
- Conexão com a internet para consultar lançamentos e baixar APKs.

## Instalar ou atualizar o Galaxy Shutter Mute

1. Inicie o Shizuku, abra o Galaxy Shutter Mute Manager e conceda acesso ao Shizuku para o Manager.
2. Toque em **Instalar Galaxy Shutter Mute** ou **Atualizar**. Para usar um APK salvo no dispositivo, toque em **Instalar a partir de arquivo APK** e selecione o arquivo.
3. Após a instalação, toque em **Abrir Galaxy Shutter Mute**. **Na versão 1.2 ou superior do aplicativo principal, conceda acesso ao Shizuku também dentro dele.**

### Origem do APK, comparação de versões e verificação de assinatura

- O Manager verifica até cinco páginas de lançamentos, exibe o lançamento público mais recente com um APK anexado (rascunhos são ignorados) e detecta atualizações usando comparação de versões **SemVer 2.0.0**.
- Quando as notas de versão possuem seções em vários idiomas, o Manager exibe automaticamente a seção correspondente ao idioma atual do aplicativo (com fallback para o idioma base ou inglês).
- A origem padrão é [OneUI Mods](https://github.com/OneUI-Mods). Para alterá-la, abra **Configurações**, informe a URL da API do GitHub Releases em **URL do GitHub Releases** e toque em **Salvar**.
- Antes de instalar qualquer APK (baixado ou selecionado localmente), o Manager verifica o nome do pacote e o certificado de assinatura.

## Idiomas suportados

O aplicativo oferece suporte a todos os 10 idiomas abaixo:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

No Android 13 ou superior, é possível definir o idioma do Manager individualmente em **Configurações → Aplicativos → Idiomas dos apps** (`android:localeConfig`).

## Design e licenças

- **Material You (Dynamic Color)** adapta as cores da interface Material 3 ao seu papel de parede. Em dispositivos compatíveis com Android 12 ou superior, a opção pode ser alternada em **Configurações**; quando desativada ou indisponível, o tema azul padrão é usado.
- Em **Configurações**, toque em **Licenças de código aberto** para abrir a visualização em tela cheia com as licenças do Manager e de suas bibliotecas, com busca, leitura, cópia do texto completo e suporte a fontes grandes.

## Observações importantes

- O Manager em si não alterna o som do obturador da câmera diretamente. A possibilidade de alterar essa configuração depende do dispositivo e da versão do app Câmera.
- Os testes em dispositivos físicos cobrem até Android 16 / One UI 8.5. O Android 17 ainda não foi verificado em hardware real.
- Se o Shizuku tiver sido encerrado, reinicie-o antes de usar o Manager.
- O Galaxy Shutter Mute Manager não é um aplicativo oficial da Samsung.

## Relato de bugs e desenvolvimento

Relate problemas em [Issues](https://github.com/OneUI-Mods/galaxy-shutter-mute-manager/issues), informando modelo do dispositivo, versão do sistema, versões do Manager e do Galaxy Shutter Mute e os passos para reproduzir.

Para manter o APK de lançamento compacto, a compilação aplica redução de código e recursos com R8, inclui apenas a ABI `arm64-v8a` e mantém somente os recursos dos 10 idiomas suportados.

[Guia do desenvolvedor (japonês)](development.md) · [Ambiente de compilação](build-environment.md) · [LICENSE](../LICENSE)

## Apoie o desenvolvimento

Se este projeto é útil para você, considere apoiar meu trabalho pelo [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Apoie o desenvolvimento](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
