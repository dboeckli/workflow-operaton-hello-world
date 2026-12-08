# AGENTS.md

## Projekt

`workflow-operaton-hello-world` — Operaton-BPM (Camunda-7-Fork) Hello-World-Spring-Boot-App (`ch.bpm.workflow.operaton`).
Eigenes Helm-Chart unter `helm-charts/workflow-operaton-hello-world/` inkl. lokalem LDAP-Subchart (`charts/ldap`).
Siehe README.md für Build/Kubernetes/Helm-Anleitung.

## Kommandos

| Zweck | Befehl |
|---|---|
| Format/Spotless prüfen | `./mvnw validate` |
| Build (ohne Docker/Start) | `./mvnw package -Dskip.docker.build=true -Dskip.start.stop.springboot=true` |
| Voll-Build inkl. Helm (lint/template/package) | `./mvnw clean install -Dskip.start.stop.springboot=true` |
| Tests | `./mvnw test` |
| OpenAPI-Specs erzeugen (startet App, haengt Artefakte an) | `./mvnw verify -DskipTests -Dskip.docker.build=true` |

## Sandbox

- Kit: opencode-sandbox-kit (README → Sandbox). Sandbox-Quirk: vor jedem `./mvnw`
  `export npm_config_bin_links=false` (Spotless/prettier → EPERM im Mount).
- Maven-Auflösung nutzt bei Mount `C:\development\maven-repo:ro` den Host-Cache; GitHub-Packages-Zugriff
  (`github-maven`-Secret) läuft über den Kit-Proxy. Nur echte Maven-Builds sind repräsentativ
  (`mvn dependency:get` ignoriert settings-`<proxies>`).
- Formatting: shfmt `3.14.1` (Spotless `<shfmt>` + CI `mfinelli/setup-shfmt@v4`).
- Helm: CI pinnt `v4.3.2` via `azure/setup-helm@v5.1.0`; die Sandbox liefert Helm 4 als `helm` (`helm4` ist ein
  Symlink darauf). Der frühere Workaround `-Dhelm.executable=helm4` ist nicht nötig.

## Hinweise

- Webapps Neo (Preact-SPA, Technical Preview) ist additiv parallel aktiviert unter `/neo`
  (`operaton.bpm.webapp.neo.enabled` / `operaton.bpm.webapp.neo.application-path`); die klassische GUI bleibt unter `/operaton/`.
- Registry-/Migrations-Entscheidungen: opencode-sandbox-kit Buchhaltung #44.
- Onboarding-Drehbuch: opencode-sandbox-kit #45 (dieses Projekt: Issue #188).
