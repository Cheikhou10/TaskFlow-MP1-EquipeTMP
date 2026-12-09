package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GestionnaireTachesTest {

    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void setUp() {
        gestionnaire = new GestionnaireTaches();
    }

    @Test
    @DisplayName("Une tâche peut être ajoutée")
    void testAjouterTache() {
        int id = gestionnaire.ajouterTache("Réviser Java", "Normale");

        assertEquals(1, id);
        assertEquals(1, gestionnaire.getTaches().size());
        assertEquals("Réviser Java", gestionnaire.getTaches().get(0).getTitre());
        assertEquals(Priorite.NORMALE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Le titre est nettoyé des espaces inutiles")
    void testNettoyerTitre() {
        gestionnaire.ajouterTache("  Réviser Java  ", "Normale");

        assertEquals("Réviser Java", gestionnaire.getTaches().get(0).getTitre());
    }

    @Test
    @DisplayName("Un titre nul est refusé")
    void testTitreNull() {
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouterTache(null, "Normale"));
    }

    @Test
    @DisplayName("Un titre vide est refusé")
    void testTitreVide() {
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouterTache("   ", "Normale"));
    }

    @Test
    @DisplayName("Une priorité vide devient normale")
    void testPrioriteVide() {
        gestionnaire.ajouterTache("Tâche", " ");
        assertEquals(Priorite.NORMALE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @ParameterizedTest
    @CsvSource({
            "Basse, BASSE",
            "normale, NORMALE",
            "Élevée, ELEVEE",
            "elevee, ELEVEE",
            "haute, ELEVEE"
    })
    @DisplayName("Les priorités acceptées sont normalisées")
    void testPrioritesValides(String entree, String resultatAttendu) {
        gestionnaire.ajouterTache("Tâche", entree);
        assertEquals(Priorite.valueOf(resultatAttendu), gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Une priorité avec accent Unicode décomposé est acceptée")
    void testPrioriteAvecAccentUnicodeDecompose() {
        String priorite = "E\u0301leve\u0301e";
        gestionnaire.ajouterTache("Tâche", priorite);
        assertEquals(Priorite.ELEVEE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Une priorité inconnue est refusée")
    void testPrioriteInvalide() {
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.ajouterTache("Tâche", "Urgente"));
        assertTrue(gestionnaire.getTaches().isEmpty());
    }

    @Test
    @DisplayName("Les identifiants sont générés automatiquement")
    void testIdentifiantsSuccessifs() {
        int premierId = gestionnaire.ajouterTache("Tâche 1", "Basse");
        int deuxiemeId = gestionnaire.ajouterTache("Tâche 2", "Normale");

        assertAll(
                () -> assertEquals(1, premierId),
                () -> assertEquals(2, deuxiemeId),
                () -> assertEquals(3, gestionnaire.getProchainId()));
    }

    @Test
    @DisplayName("Une tâche peut être marquée comme terminée")
    void testMarquerTerminee() {
        int id = gestionnaire.ajouterTache("Tâche", "Normale");
        gestionnaire.marquerTerminee(id);

        assertTrue(gestionnaire.getTaches().get(0).isTerminee());
        assertEquals(Statut.TERMINEE, gestionnaire.getTaches().get(0).getStatut());
    }

    @Test
    @DisplayName("Ne pas terminer deux fois la même tâche")
    void neDevraitPasTerminerDeuxFoisUneTache() {
        int id = gestionnaire.ajouterTache("Terminer le projet", "Normale");
        gestionnaire.marquerTerminee(id);
        gestionnaire.marquerTerminee(id);
        assertEquals(Statut.TERMINEE, gestionnaire.getTaches().get(0).getStatut());
    }

    @Test
    @DisplayName("Ne pas terminer une tâche avec un identifiant inexistant")
    void nePasTerminerTacheInexistante() {
        gestionnaire.ajouterTache("Réviser Java", "Normale");
        gestionnaire.marquerTerminee(999);
        assertFalse(gestionnaire.getTaches().get(0).isTerminee());
    }

    @Test
    @DisplayName("Une priorité existante peut être modifiée")
    void testModifierPriorite() {
        int id = gestionnaire.ajouterTache("Tâche", "Normale");
        gestionnaire.modifierPriorite(id, "Elevee");
        assertEquals(Priorite.ELEVEE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Une priorité invalide ne modifie pas la tâche")
    void testModifierPrioriteInvalide() {
        int id = gestionnaire.ajouterTache("Tâche", "Normale");
        gestionnaire.modifierPriorite(id, "Urgente");
        assertEquals(Priorite.NORMALE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Ne modifie pas la priorité d'une tâche inexistante")
    void nePasModifierPrioriteTacheInexistante() {
        gestionnaire.ajouterTache("Réviser Java", "Normale");
        gestionnaire.modifierPriorite(999, "Élevée");
        assertEquals(Priorite.NORMALE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("La priorité élevée avec accent peut être attribuée")
    void modifierPrioriteAvecAccent() {
        int id = gestionnaire.ajouterTache("Réviser Java", "Normale");
        gestionnaire.modifierPriorite(id, "Élevée");
        assertEquals(Priorite.ELEVEE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Une échéance valide peut être ajoutée")
    void testAjouterEcheance() {
        int id = gestionnaire.ajouterTache("Tâche", "Normale");
        gestionnaire.gererEcheance(id, "2026-12-15");
        assertEquals(LocalDate.of(2026, 12, 15), gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    @DisplayName("Une date au mauvais format est refusée")
    void testFormatEcheanceInvalide() {
        int id = gestionnaire.ajouterTache("Tâche", "Normale");
        gestionnaire.gererEcheance(id, "15-12-2026");
        assertNull(gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    @DisplayName("Une date inexistante est refusée")
    void testDateInexistante() {
        int id = gestionnaire.ajouterTache("Tâche", "Normale");
        gestionnaire.gererEcheance(id, "2026-02-30");
        assertNull(gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    @DisplayName("Une échéance peut être retirée")
    void testRetirerEcheance() {
        int id = gestionnaire.ajouterTache("Tâche", "Normale");
        gestionnaire.gererEcheance(id, "2026-12-15");
        gestionnaire.gererEcheance(id, "");
        assertNull(gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    @DisplayName("Refuser un chemin de données vide")
    void devraitRefuserUnCheminVide() {
        assertThrows(IllegalArgumentException.class, () -> new GestionnaireTaches(" "));
    }

    @ParameterizedTest
    @CsvSource({
            "2028-02-28, true",
            "2028-02-29, true",
            "2028-02-30, false",
            "2027-02-29, false"
    })
    @DisplayName("Verifier les dates limites de fevrier")
    void testDatesLimites(String date, boolean valide) {
        int id = gestionnaire.ajouterTache("Reviser Java", "Normale");
        gestionnaire.gererEcheance(id, date);

        if (valide) {
            assertEquals(LocalDate.parse(date), gestionnaire.getTaches().get(0).getEcheance());
        } else {
            assertNull(gestionnaire.getTaches().get(0).getEcheance());
        }
    }
}