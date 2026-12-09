
package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConfigurationTest {

    @Test
    @DisplayName("Charger une configuration valide")
    void devraitChargerUneConfigurationValide() {
        Properties systeme = new Properties();
        Map<String, String> environnement = new HashMap<>();
        environnement.put("APP_ENV", "dev");

        Properties fichierEnv = new Properties();
        Properties profil = new Properties();
        profil.setProperty("taskflow.donnees", "data/test.csv");
        profil.setProperty("taskflow.exports", "exports-test");
        profil.setProperty("rapports.url", "http://localhost:8080/rapports");
        profil.setProperty("rapports.cle", "cle-factice-test");

        Configuration configuration = new Configuration(
                systeme, environnement, fichierEnv, new Properties(), profil);

        assertAll(
                () -> assertEquals("dev", configuration.getEnvironnement()),
                () -> assertEquals("data/test.csv", configuration.getCheminDonnees()),
                () -> assertEquals("exports-test", configuration.getCheminExports()),
                () -> assertEquals("http://localhost:8080/rapports",
                        configuration.getRapportsUrl()),
                () -> assertEquals("cle-factice-test", configuration.getRapportsCle())
        );
    }

    @Test
    @DisplayName("Refuser un environnement invalide")
    void devraitRefuserUnEnvironnementInvalide() {
        Properties systeme = new Properties();
        Map<String, String> environnement = new HashMap<>();
        environnement.put("APP_ENV", "invalide");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new Configuration(
                        systeme, environnement, new Properties(),
                        new Properties(), new Properties())
        );

        org.junit.jupiter.api.Assertions.assertTrue(
                exception.getMessage().contains("APP_ENV invalide"));
    }

    @Test
    @DisplayName("Refuser une clé de rapports absente")
    void devraitRefuserUneCleAbsente() {
        Properties systeme = new Properties();
        Map<String, String> environnement = new HashMap<>();
        environnement.put("APP_ENV", "dev");

        assertThrows(
                IllegalStateException.class,
                () -> new Configuration(
                        systeme, environnement, new Properties(),
                        new Properties(), new Properties())
        );
    }

    @Test
    @DisplayName("Refuser une clé de rapports vide")
    void devraitRefuserUneCleVide() {
        Properties systeme = new Properties();
        Map<String, String> environnement = new HashMap<>();
        environnement.put("APP_ENV", "dev");

        Properties profil = new Properties();
        profil.setProperty("rapports.cle", "   ");

        assertThrows(
                IllegalStateException.class,
                () -> new Configuration(
                        systeme, environnement, new Properties(),
                        new Properties(), profil)
        );
    }

    @Test
    @DisplayName("Les propriétés système sont prioritaires")
    void devraitDonnerPrioriteAuxProprietesSysteme() {
        Properties systeme = new Properties();
        systeme.setProperty("taskflow.donnees", "systeme.csv");

        Map<String, String> environnement = new HashMap<>();
        environnement.put("APP_ENV", "dev");
        environnement.put("TASKFLOW_DONNEES", "environnement.csv");

        Properties fichierEnv = new Properties();
        fichierEnv.setProperty("TASKFLOW_DONNEES", "dotenv.csv");
        fichierEnv.setProperty("RAPPORTS_CLE", "cle-factice-test");

        Properties profil = new Properties();
        profil.setProperty("taskflow.donnees", "profil.csv");

        Properties commun = new Properties();
        commun.setProperty("taskflow.donnees", "commun.csv");

        Configuration configuration = new Configuration(
                systeme, environnement, fichierEnv, commun, profil);

        assertEquals("systeme.csv", configuration.getCheminDonnees());
    }

    @Test
    @DisplayName("Les variables d'environnement sont prioritaires sur le fichier .env")
    void devraitDonnerPrioriteAuxVariablesEnvironnement() {
        Properties systeme = new Properties();

        Map<String, String> environnement = new HashMap<>();
        environnement.put("APP_ENV", "dev");
        environnement.put("TASKFLOW_DONNEES", "environnement.csv");

        Properties fichierEnv = new Properties();
        fichierEnv.setProperty("TASKFLOW_DONNEES", "dotenv.csv");
        fichierEnv.setProperty("RAPPORTS_CLE", "cle-factice-test");

        Properties profil = new Properties();
        profil.setProperty("taskflow.donnees", "profil.csv");

        Properties commun = new Properties();
        commun.setProperty("taskflow.donnees", "commun.csv");

        Configuration configuration = new Configuration(
                systeme, environnement, fichierEnv, commun, profil);

        assertEquals("environnement.csv", configuration.getCheminDonnees());
    }

    @Test
    @DisplayName("Le fichier .env est prioritaire sur les propriétés")
    void devraitDonnerPrioriteAuFichierEnv() {
        Properties systeme = new Properties();

        Map<String, String> environnement = new HashMap<>();
        environnement.put("APP_ENV", "dev");

        Properties fichierEnv = new Properties();
        fichierEnv.setProperty("TASKFLOW_DONNEES", "dotenv.csv");
        fichierEnv.setProperty("RAPPORTS_CLE", "cle-factice-test");

        Properties profil = new Properties();
        profil.setProperty("taskflow.donnees", "profil.csv");

        Properties commun = new Properties();
        commun.setProperty("taskflow.donnees", "commun.csv");

        Configuration configuration = new Configuration(
                systeme, environnement, fichierEnv, commun, profil);

        assertEquals("dotenv.csv", configuration.getCheminDonnees());
    }

    @Test
    @DisplayName("Le profil est prioritaire sur la configuration commune")
    void devraitDonnerPrioriteAuProfil() {
        Properties systeme = new Properties();

        Map<String, String> environnement = new HashMap<>();
        environnement.put("APP_ENV", "dev");

        Properties fichierEnv = new Properties();
        fichierEnv.setProperty("RAPPORTS_CLE", "cle-factice-test");

        Properties profil = new Properties();
        profil.setProperty("taskflow.donnees", "profil.csv");

        Properties commun = new Properties();
        commun.setProperty("taskflow.donnees", "commun.csv");

        Configuration configuration = new Configuration(
                systeme, environnement, fichierEnv, commun, profil);

        assertEquals("profil.csv", configuration.getCheminDonnees());
    }
  @Test
@DisplayName("Utiliser dev comme environnement par defaut")
void devraitUtiliserDevParDefaut() {
    // Arrange
    Properties systeme = new Properties();
    Map<String, String> environnement = new HashMap<>();
    Properties fichierEnv = new Properties();
    fichierEnv.setProperty("RAPPORTS_CLE", "cle-factice-test");

    // Act
    Configuration configuration = new Configuration(
            systeme, environnement, fichierEnv,
            new Properties(), new Properties());

    // Assert
    assertEquals("dev", configuration.getEnvironnement());
}  
}
