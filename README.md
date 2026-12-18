# TaskFlow — Gestionnaire de tâches

Application Java en ligne de commande pour gérer une liste de tâches, avec exportation Excel, sauvegarde locale, configuration multi-environnement et conteneurisation Docker.

## Équipe
- Aminata Samb
- Mame Faty Gueye
- Ndiaye Fatimata
- Fatou Diakhaté
- Cheikh Omar Diouf

## Version
Version actuelle : **1.2.0**

## Fonctionnalités
- Ajouter une tâche (titre, priorité, échéance)
- Afficher la liste des tâches
- Marquer une tâche comme terminée
- Modifier la priorité (gérée via des Enums)
- Gérer l'échéance (attribuer, modifier, retirer)
- Sauvegarder et recharger les données (fichier CSV compatible avec la v1.0.0)
- Exporter la liste des tâches vers un fichier Excel (`.xlsx`)
- Afficher un résumé (nombre de tâches par statut, tâches en retard, URL du service, clé masquée)
- Configuration multi-environnement (`dev`, `test`, `prod`) via `APP_ENV`
- Gestion des secrets via `.env` (non versionné) et `.env.example`

## Prérequis
- Java 21 (ou version ultérieure)
- Docker Desktop (pour l'exécution en conteneur)
- Git
- Le Maven Wrapper est inclus dans le projet (aucune installation manuelle de Maven n'est nécessaire)

## Compilation

```bash
./mvnw clean package
```

## Exécution en local

```bash
java -jar target/taskflow-1.2.0-all.jar
```

## Exécution avec Docker

```bash
docker compose build
docker compose run --rm taskflow
```

## Vérification automatique des scénarios

```bash
export RAPPORTS_CLE="valeur_de_test"
./verification/rejouer.sh
```

## Structure du projet
- `src/main/java/ca/inf1763/equipetmp/` : code source Java
- `src/test/java/` : tests unitaires JUnit
- `verification/` : scénarios, références et script de vérification
- `docs/` : documentation technique
- `.github/workflows/` : pipeline GitHub Actions (CI/CD)
- `Dockerfile`, `compose.yaml`, `.dockerignore` : conteneurisation
- `data/` : fichier de sauvegarde CSV (généré, ignoré par Git)
- `logs/` : journaux (générés, ignorés par Git)

## Auteurs
Projet réalisé par l'équipe TMP.
