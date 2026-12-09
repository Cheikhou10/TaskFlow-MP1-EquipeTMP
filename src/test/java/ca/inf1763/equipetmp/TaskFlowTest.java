
package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TaskFlowTest {

    @TempDir
    Path dossierTemporaire;

    private final Map<String, String> proprietesOriginales = new HashMap<>();

    private static final String[] PROPRIETES = {
        "APP_ENV",
        "taskflow.donnees",
        "taskflow.exports",
        "rapports.cle"
    };

    @BeforeEach
    void configurerEnvironnementTest() {
        for (String propriete : PROPRIETES) {
            proprietesOriginales.put(propriete, System.getProperty(propriete));
        }

        System.setProperty("APP_ENV", "test");
        System.setProperty("taskflow.donnees",
                dossierTemporaire.resolve("taches.csv").toString());
        System.setProperty("taskflow.exports",
                dossierTemporaire.resolve("exports").toString());
        System.setProperty("rapports.cle", "cle-test-temporaire");
    }

    @AfterEach
    void restaurerEnvironnement() {
        for (String propriete : PROPRIETES) {
            String ancienneValeur = proprietesOriginales.get(propriete);

            if (ancienneValeur == null) {
                System.clearProperty(propriete);
            } else {
                System.setProperty(propriete, ancienneValeur);
            }
        }
    }

    @Test
    void devraitExecuterLesFonctionnalitesPrincipalesDuMenu() throws Exception {
        String saisies =
                "1\n" +
                "Tache de test\n" +
                "\n" +
                "\n" +
                "2\n" +
                "4\n" +
                "1\n" +
                "Elevee\n" +
                "5\n" +
                "1\n" +
                "2026-12-15\n" +
                "3\n" +
                "1\n" +
                "6\n" +
                "7\n" +
                "\n" +
                "0\n";

        executerApplication(saisies);

        Path fichierDonnees = dossierTemporaire.resolve("taches.csv");
        Path fichierExcel = dossierTemporaire.resolve("exports/taches.xlsx");

        assertTrue(Files.exists(fichierDonnees));
        assertTrue(Files.readString(fichierDonnees).contains("Tache de test"));
        assertTrue(Files.exists(fichierExcel));
    }

    @Test
    void devraitGererUnChoixInvalideEtUnIdentifiantNonNumerique() {
        String saisies = "x\n3\nabc\n0\n";

        String resultat = executerApplication(saisies);

        assertTrue(resultat.contains("Choix invalide."));
        assertTrue(resultat.contains(
                "Erreur : l'identifiant doit etre un nombre."));
    }

    @Test
    void devraitAfficherLeMenuEtQuitterCorrectement() {
        String resultat = executerApplication("0\n");

        assertTrue(resultat.contains("MENU TASKFLOW"));
        assertTrue(resultat.contains(
                "Merci d'avoir utilise TaskFlow."));
    }

    private String executerApplication(String saisies) {
        var entreeOriginale = System.in;
        var sortieOriginale = System.out;

        ByteArrayOutputStream sortie = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(
                    saisies.getBytes(StandardCharsets.UTF_8)));

            System.setOut(new PrintStream(
                    sortie, true, StandardCharsets.UTF_8));

            TaskFlow.main(new String[0]);

            return sortie.toString(StandardCharsets.UTF_8);

        } finally {
            System.setIn(entreeOriginale);
            System.setOut(sortieOriginale);
        }
    }
    @Test
@org.junit.jupiter.api.DisplayName("Afficher le resume sans divulguer la cle")
void devraitAfficherResume() {
    // Arrange
    java.io.InputStream ancienneEntree = System.in;
    java.io.PrintStream ancienneSortie = System.out;
    String ancienneCle = System.getProperty("rapports.cle");

    ByteArrayOutputStream sortie = new ByteArrayOutputStream();

    try {
        System.setProperty("rapports.cle", "secret-factice-123");
        System.setIn(new ByteArrayInputStream("8\n0\n".getBytes()));
        System.setOut(new java.io.PrintStream(sortie));

        // Act
        TaskFlow.main(new String[0]);

        // Assert
        String resultat = sortie.toString();

        assertTrue(resultat.contains("RESUME"));
        assertTrue(resultat.contains("Taches en retard"));
        assertTrue(resultat.contains("URL du service"));
        assertTrue(resultat.contains("********"));
        assertTrue(!resultat.contains("secret-factice-123"));

    } finally {
        System.setIn(ancienneEntree);
        System.setOut(ancienneSortie);

        if (ancienneCle == null) {
            System.clearProperty("rapports.cle");
        } else {
            System.setProperty("rapports.cle", ancienneCle);
        }
    }
}
}
