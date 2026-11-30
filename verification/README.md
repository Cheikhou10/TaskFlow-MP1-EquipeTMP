# Filet de securite - TaskFlow

## 1. Objectif

Le filet de securite permet de verifier que les refactorings ne modifient pas le comportement observable de l'application TaskFlow.

## 2. Scenarios de verification

| Scenario | Fonctionnalite verifiee |
|---|---|
| 01 | Affichage d'une liste vide |
| 02 | Ajout et affichage d'une tache |
| 03 | Modification de la priorite |
| 04 | Ajout et retrait d'une echeance |
| 05 | Marquage d'une tache comme terminee |
| 06 | Sauvegarde et rechargement des donnees |
| 07 | Gestion des saisies invalides |

## 3. Organisation des fichiers

## 3. Organisation des fichiers

- `scenarios/` : saisies utilisateur de la version de reference.
- `scenarios-maven/` : scenarios adaptes a la version Maven.
- `references/` : resultats de reference conserves.
- `rapports/` : resultats des comparaisons.
- `rejouer.sh` : script automatique de verification.

## 4. Version de reference

L'etiquette `v1.0.0` correspond a la version initiale du mini-projet 1. Cependant, cette version presente huit erreurs de compilation dans le fichier `TaskFlow.java`, notamment des traces de conflits de fusion.

Le commit `5825d5e8322012eb271a8897db46eb4834593042`, intitule "Corriger et restaurer le menu principal TaskFlow", a donc ete utilise comme base de reference provisoire.

Le fichier `TestUS03.java` a ete exclu de la compilation, car il appelle une methode inexistante.

Ce choix reste soumis a la validation de l'equipe et du professeur. L'etiquette originale `v1.0.0` n'a pas ete modifiee.

## 5. Execution des verifications

Depuis la racine du projet, executer :

```bash
./mvnw clean package
./mvnw dependency:copy-dependencies
bash verification/rejouer.sh
```

Le script compare les resultats obtenus aux references
avec la commande `diff`.

- [OK] : aucune difference detectee.
- [ECHEC] : differences detectees.

Les scenarios sont executes dans un dossier temporaire
afin de proteger les donnees reelles de l'application.

Le script prend en charge Windows, Linux et macOS.
Les tests ont ete effectues sous Windows avec Git Bash.

Les huit executions se terminent sans exception Java.
Cependant, les huit comparaisons textuelles restent
en echec en raison des differences observees.

La non-regression stricte reste a valider.

## 6. Critere de reussite

Les huit fichiers de resultats correspondant aux sept scenarios doivent etre identiques aux fichiers de reference. Toute difference est signalee comme un echec de verification.