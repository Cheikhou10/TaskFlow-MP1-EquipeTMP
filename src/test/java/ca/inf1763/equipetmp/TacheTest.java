
package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TacheTest {

    @Test
    @DisplayName("Créer une tâche avec les valeurs par défaut")
    void devraitCreerUneTacheAvecValeursParDefaut() {
        // Arrange
        Tache tache = new Tache(1, "Faire les tests");

        // Act et Assert
        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals("Faire les tests", tache.getTitre()),
                () -> assertEquals(Priorite.NORMALE, tache.getPriorite()),
                () -> assertEquals(null, tache.getEcheance()),
                () -> assertEquals(Statut.A_FAIRE, tache.getStatut()),
                () -> assertFalse(tache.isTerminee())
        );
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche")
    void devraitModifierLaPriorite() {
        // Arrange
        Tache tache = new Tache(2, "Préparer le rapport");

        // Act
        tache.setPriorite(Priorite.ELEVEE);

        // Assert
        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("Ajouter une échéance à une tâche")
    void devraitAjouterUneEcheance() {
        // Arrange
        Tache tache = new Tache(3, "Terminer le projet");
        LocalDate echeance = LocalDate.of(2026, 12, 15);

        // Act
        tache.setEcheance(echeance);

        // Assert
        assertEquals(echeance, tache.getEcheance());
    }

    @Test
    @DisplayName("Supprimer l'échéance d'une tâche")
    void devraitSupprimerUneEcheance() {
        // Arrange
        Tache tache = new Tache(4, "Préparer la présentation");
        tache.setEcheance(LocalDate.of(2026, 12, 20));

        // Act
        tache.setEcheance(null);

        // Assert
        assertEquals(null, tache.getEcheance());
    }

    @Test
    @DisplayName("Marquer une tâche comme terminée")
    void devraitMarquerUneTacheCommeTerminee() {
        // Arrange
        Tache tache = new Tache(5, "Faire la vérification");

        // Act
        tache.setTerminee(true);

        // Assert
        assertAll(
                () -> assertEquals(Statut.TERMINEE, tache.getStatut()),
                () -> assertTrue(tache.isTerminee())
        );
    }

    @Test
    @DisplayName("Remettre une tâche au statut à faire")
    void devraitRemettreUneTacheAFaire() {
        // Arrange
        Tache tache = new Tache(6, "Corriger le code");
        tache.setTerminee(true);

        // Act
        tache.setTerminee(false);

        // Assert
        assertAll(
                () -> assertEquals(Statut.A_FAIRE, tache.getStatut()),
                () -> assertFalse(tache.isTerminee())
        );
    }

    @Test
    @DisplayName("Afficher correctement une tâche sans échéance")
    void devraitAfficherUneTacheSansEcheance() {
        // Arrange
        Tache tache = new Tache(7, "Vérifier le système");

        // Act
        String resultat = tache.toString();

        // Assert
        assertEquals("#7 | Vérifier le système | Normale | aucune | A faire", resultat);
    }

    @Test
    @DisplayName("Afficher correctement une tâche avec échéance")
    void devraitAfficherUneTacheAvecEcheance() {
        // Arrange
        Tache tache = new Tache(8, "Livrer le travail");
        tache.setPriorite(Priorite.ELEVEE);
        tache.setEcheance(LocalDate.of(2026, 12, 15));
        tache.setStatut(Statut.TERMINEE);

        // Act
        String resultat = tache.toString();

        // Assert
        assertEquals("#8 | Livrer le travail | Elevee | 2026-12-15 | Terminee", resultat);
    }
}
