# TaskFlow — Gestionnaire de tâches

Application Java en ligne de commande pour gérer une liste de tâches, avec exportation Excel et sauvegarde locale.

## Équipe
- Aminata Samb
- Mame Faty Gueye
- Ndiaye Fatimata
- Fatou Diakhaté
- Cheikh Omar Diouf

## Fonctionnalités

- Ajouter une tâche (titre, priorité, échéance)
- Afficher la liste des tâches
- Marquer une tâche comme terminée
- Modifier la priorité (gérée via des Enums)
- Gérer l'échéance (attribuer, modifier, retirer)
- Sauvegarder et recharger les données (fichier CSV compatible avec la v1.0.0)
- **Nouveau :** Exporter la liste des tâches vers un fichier Excel (`.xlsx`)

## Prérequis

- **Java 21** (ou version ultérieure)
- Le Maven Wrapper est inclus dans le projet (aucune installation manuelle de Maven n'est nécessaire).

## Compilation

Pour compiler le projet et générer le fichier JAR exécutable :
```bash
.\mvnw.cmd clean package
