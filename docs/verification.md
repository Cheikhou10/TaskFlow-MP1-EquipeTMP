# Verifications manuelles - TaskFlow

Ce document presente les scenarios de verification executes sur l'application.

## Format

Pour chaque scenario :

- **Donnees utilisees**
- **Resultat attendu**
- **Resultat observe**
- **Conclusion**

## Scenarios

### US-07 - Marquer une tache comme terminee

- **Donnees utilisees :** tache #1 intitulee « Verifier la sauvegarde du serveur », initialement non terminee.
- **Resultat attendu :** le statut de la tache passe a terminee et un message de confirmation s'affiche.
- **Resultat observe :** le message de confirmation s'affiche et le statut devient `true`.
- **Conclusion :** reussi.

### US-08 - Signaler un identifiant inconnu lors du marquage

- **Donnees utilisees :** identifiant #99, qui ne correspond a aucune tache.
- **Resultat attendu :** un message d'erreur s'affiche et aucune tache n'est modifiee.
- **Resultat observe :** un message indiquant que l'identifiant #99 n'existe pas s'affiche.
- **Conclusion :** reussi.

### US-09 - Modifier la priorite d'une tache

- **Donnees utilisees :** tache #1 intitulee « Verifier la sauvegarde du serveur ».
- **Resultat attendu :** une priorite valide est appliquee a la tache.
- **Resultat observe :** la priorite devient « Elevee », puis « Basse » lors des tests.
- **Conclusion :** reussi.

### US-09 - Refuser une priorite invalide

- **Donnees utilisees :** tache #1 avec la priorite « Elevee », puis saisie de la valeur « Urgente ».
- **Resultat attendu :** un message d'erreur s'affiche et la priorite precedente est conservee.
- **Resultat observe :** la priorite reste « Elevee » apres le refus de « Urgente ».
- **Conclusion :** reussi.

### US-09 - Signaler un identifiant inconnu lors du changement de priorite

- **Donnees utilisees :** identifiant #99, qui ne correspond a aucune tache.
- **Resultat attendu :** un message d'erreur s'affiche et aucune priorite n'est modifiee.
- **Resultat observe :** un message indiquant que l'identifiant #99 n'existe pas s'affiche.
- **Conclusion :** reussi.
## A.1 - Filet de securite et non-regression

### Conditions de verification

- Compilation avec Maven Wrapper : reussie.
- Execution sous Windows avec Git Bash.
- Utilisation de dossiers temporaires.
- Sept scenarios et huit comparaisons textuelles.

### Resultats

| Scenario | Comportement fonctionnel | Comparaison textuelle |
|---|---|---|
| Liste vide | Correct | Echec |
| Ajout de tache | Correct | Echec |
| Modification de priorite | Correct | Echec |
| Gestion de l'echeance | Correct | Echec |
| Statut termine | Correct | Echec |
| Sauvegarde | Correct | Echec |
| Rechargement | Correct | Echec |
| Saisies invalides | Correct | Echec |

### Differences observees

- Suppression des accents dans les messages.
- Modification de la presentation du menu.
- Ajout de l'option d'exportation Excel.
- Ajout de la saisie de l'echeance.
- Reformulation des messages utilisateur.

Le double message de fermeture a ete corrige.

### Conclusion

Les huit executions se terminent sans exception Java.
Les comportements fonctionnels testes sont corrects.

Cependant, la non-regression textuelle stricte
n'est pas validee.

Le tag v1.0.0 presente des erreurs de compilation.
Le commit 5825d5e est utilise comme reference provisoire,
sous reserve de validation.

Les references sont conservees sans modification.

Le rapport detaille est disponible dans
verification/rapports/comparaison-maven.txt.