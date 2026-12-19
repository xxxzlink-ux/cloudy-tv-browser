# cl0udly TV Browser

Navegador muito leve para Android TV / Google TV (32-bit), focado em modo desktop.

## Características
- WebView leve (sem engine própria)
- Modo desktop por padrão (User-Agent de desktop)
- Botão para alternar Desktop/Mobile
- Barra simples: Voltar, Avançar, Recarregar, Início, URL, Ir
- Compatível com controle remoto (D-pad/foco)
- Alvo: Android 14 (API 34), minSdk 23
- ABI: armeabi-v7a (32-bit) para Google TV 32-bit

## Como compilar
1. Abra esta pasta no Android Studio (Giraffe+).
2. Use JDK 17.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).

Ou por linha de comando (com Android SDK instalado):
```bash
./gradlew assembleRelease
```

## Observação
Para instalar em TV, ative "Fontes desconhecidas" e envie o APK por USB/rede (ex.: "Send Files to TV").
