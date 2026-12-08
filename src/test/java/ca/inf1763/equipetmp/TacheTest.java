
package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TacheTest {

    @Test
    @DisplayName("Créer une tâche avec les valeurs par défaut")
    void devraitCreerUneTacheAvecValeursParDefaut() {
        Tache tache = new Tache(1, "Faire les tests");

        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals("Faire les tests", tache.getTitre()),
                () -> assertEquals(Priorite.NORMALE, tache.getPriorite()),
                () -> assertNull(tache.getEcheance()),
                () -> assertEquals(Statut.A_FAIRE, tache.getStatut()),
                () -> assertFalse(tache.isTerminee())
        );
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche")
    void devraitModifierLaPriorite() {
        Tache tache = new Tache(2, "Préparer le rapport");

        tache.setPriorite(Priorite.ELEVEE);

        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("Ajouter une échéance à une tâche")
    void devraitAjouterUneEcheance() {
        Tache tache = new Tache(3, "Terminer le projet");
        LocalDate echeance = LocalDate.of(2026, 12, 15);

        tache.setEcheance(echeance);

        assertEquals(echeance, tache.getEcheance());
    }

    @Test
    @DisplayName("Supprimer l'échéance d'une tâche")
    void devraitSupprimerUneEcheance() {
        Tache tache = new Tache(4, "Préparer la présentation");
        tache.setEcheance(LocalDate.of(2026, 12, 20));

        tache.setEcheance(null);

        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Marquer une tâche comme terminée")
    void devraitMarquerUneTacheCommeTerminee() {
        Tache tache = new Tache(5, "Faire la vérification");

        tache.setTerminee(true);

        assertAll(
                () -> assertEquals(Statut.TERMINEE, tache.getStatut()),
                () -> assertTrue(tache.isTerminee())
        );
    }

    @Test
    @DisplayName("Remettre une tâche au statut à faire")
    void devraitRemettreUneTacheAFaire() {
        Tache tache = new Tache(6, "Corriger le code");
        tache.setTerminee(true);

        tache.setTerminee(false);

        assertAll(
                () -> assertEquals(Statut.A_FAIRE, tache.getStatut()),
                () -> assertFalse(tache.isTerminee())
        );
    }

    @Test
    @DisplayName("Afficher correctement une tâche sans échéance")
    void devraitAfficherUneTacheSansEcheance() {
        Tache tache = new Tache(7, "Vérifier le système");

        String resultat = tache.toString();

        assertEquals("#7 | Vérifier le système | Normale | aucune | A faire", resultat);
    }

    @Test
    @DisplayName("Afficher correctement une tâche avec échéance")
    void devraitAfficherUneTacheAvecEcheance() {
        Tache tache = new Tache(8, "Livrer le travail");
        tache.setPriorite(Priorite.ELEVEE);
        tache.setEcheance(LocalDate.of(2026, 12, 15));
        tache.setStatut(Statut.TERMINEE);

        String resultat = tache.toString();

        assertEquals("#8 | Livrer le travail | Elevee | 2026-12-15 | Terminee", resultat);
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est passée est en retard")
    void testTacheEnRetard() {
        Tache tache = new Tache(9, "Tâche en retard");
        tache.setEcheance(LocalDate.of(2026, 12, 6));

        assertTrue(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est aujourd'hui n'est pas en retard")
    void testEcheanceAujourdHui() {
        Tache tache = new Tache(10, "Tâche du jour");
        tache.setEcheance(LocalDate.of(2026, 12, 7));

        assertFalse(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est demain n'est pas en retard")
    void testEcheanceDemain() {
        Tache tache = new Tache(11, "Tâche de demain");
        tache.setEcheance(LocalDate.of(2026, 12, 8));

        assertFalse(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("Une tâche terminée n'est pas considérée en retard")
    void testTacheTermineePasEnRetard() {
        Tache tache = new Tache(12, "Tâche terminée");
        tache.setEcheance(LocalDate.of(2026, 12, 6));
        tache.setTerminee(true);

        assertFalse(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est pas en retard")
    void testSansEcheancePasEnRetard() {
        Tache tache = new Tache(13, "Tâche sans échéance");

        assertFalse(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }
}
