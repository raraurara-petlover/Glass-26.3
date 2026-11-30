# GLASS (GeneralLaymansAestheticSpyingScreen) - Minecraft 26.3 / NeoForge 26.3.0.118 port

Personal-use port of the 1.21.1 NeoForge build (9.0.0, LGPL-3.0; original by iChun, 1.21.1 port by Leon).
Not for redistribution of any non-LGPL parts; follow the original license when sharing source.

## Build
Requires JDK 25. A GitHub Actions workflow (.github/workflows/build.yml) builds the jar and uploads it as an artifact.

    ./gradlew build          # jar in build/libs
    ./gradlew runClient      # dev client

## Status
Ported against the real 26.3 API and compile-checked with javac 25 against NeoForge 26.3.0.118.
NOT built with Gradle and NOT run in-game by the porter. Expect runtime issues, see PORT_NOTES.md.
