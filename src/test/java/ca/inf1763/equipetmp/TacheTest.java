package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TacheTest {

    private Tache tache;

    @BeforeEach
    void setUp() {
        tache = new Tache(1, "Réviser Java");
    }

    @Test
    @DisplayName("Une tâche possède son identifiant et son titre")
    void testIdentifiantEtTitre() {
        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals("Réviser Java", tache.getTitre())
        );
    }

    @Test
    @DisplayName("Une nouvelle tâche possède la priorité normale")
    void testPrioriteParDefaut() {
        assertEquals(Priorite.NORMALE, tache.getPriorite());
    }

    @Test
    @DisplayName("Une nouvelle tâche n'est pas terminée")
    void testStatutInitial() {
        assertFalse(tache.isTerminee());
    }

    @Test
    @DisplayName("Une nouvelle tâche ne possède pas d'échéance")
    void testEcheanceInitiale() {
        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("La priorité peut être modifiée")
    void testModifierPriorite() {
        tache.setPriorite(Priorite.ELEVEE);

        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("L'échéance peut être ajoutée")
    void testAjouterEcheance() {
        LocalDate date = LocalDate.of(2026, 12, 15);
        tache.setEcheance(date);

        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("L'échéance peut être retirée")
    void testRetirerEcheance() {
        tache.setEcheance(LocalDate.of(2026, 12, 15));
        tache.setEcheance(null);

        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Le statut peut être modifié")
    void testMarquerTerminee() {
        tache.setTerminee(true);

        assertTrue(tache.isTerminee());
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est passée est en retard")
    void testTacheEnRetard() {
        tache.setEcheance(LocalDate.of(2026, 12, 6));

        assertTrue(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est aujourd'hui n'est pas en retard")
    void testEcheanceAujourdHui() {
        tache.setEcheance(LocalDate.of(2026, 12, 7));

        assertFalse(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("Une tâche dont l'échéance est demain n'est pas en retard")
    void testEcheanceDemain() {
        tache.setEcheance(LocalDate.of(2026, 12, 8));

        assertFalse(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("Une tâche terminée n'est pas considérée en retard")
    void testTacheTermineePasEnRetard() {
        tache.setEcheance(LocalDate.of(2026, 12, 6));
        tache.setTerminee(true);

        assertFalse(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est pas en retard")
    void testSansEcheancePasEnRetard() {
        assertFalse(tache.estEnRetard(LocalDate.of(2026, 12, 7)));
    }

    @Test
    @DisplayName("La représentation textuelle contient les informations de la tâche")
    void testToString() {
        String resultat = tache.toString();

        assertAll(
                () -> assertTrue(resultat.contains("#1")),
                () -> assertTrue(resultat.contains("Réviser Java")),
                () -> assertTrue(resultat.contains("Normale")),
                () -> assertTrue(resultat.contains("aucune")),
                () -> assertTrue(resultat.contains("A faire"))
        );
    }
}
