# Aventuras do JP e Macfly (Forge 1.20.1, mod_id `jpmacfly`)

## Como gerar o .jar (precisa de internet e JDK 17)
1. Instale o JDK 17 e o Gradle 8.1.1 a 8.8 (ou copie `gradlew`, `gradlew.bat` e a pasta `gradle/` do MDK Forge 1.20.1-47.2.0).
2. Na pasta do projeto rode:  `gradle build`  (ou `./gradlew build`)
3. O arquivo fica em `build/libs/jpmacfly-1.0.0.jar`. Coloque na pasta `mods` do Minecraft 1.20.1 com Forge 47.2.0+.

## Testar no jogo
`gradle runClient` abre o Minecraft de teste. No criativo, aba "Aventuras do JP e Macfly".

## Regerar texturas/estrutura
`python3 tools/generate_assets.py .`
