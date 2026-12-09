package ca.inf1763.equipetmp;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class Configuration {

    private final String environnement;
    private final String cheminDonnees;
    private final String cheminExports;
    private final String rapportsUrl;
    private final String rapportsCle;

    public Configuration() {
        this(System.getProperties(), System.getenv(), chargerEnv(),
                chargerProperties("application.properties"), null);
    }

    public Configuration(Properties proprietesSysteme,
                         Map<String, String> variablesEnvironnement,
                         Properties fichierEnv,
                         Properties configurationCommune,
                         Properties configurationProfil) {

        String env = valeur("APP_ENV", "APP_ENV", proprietesSysteme,
                variablesEnvironnement, fichierEnv, null, null);

        if (env == null || env.isBlank()) {
            env = "dev";
        }

        env = env.trim().toLowerCase();

        if (!env.equals("dev") && !env.equals("test") && !env.equals("prod")) {
            throw new IllegalStateException(
                    "APP_ENV invalide : " + env + ". Valeurs acceptées : dev, test, prod.");
        }

        this.environnement = env;

        Properties profil = configurationProfil;
        if (profil == null) {
            profil = chargerProperties("application-" + env + ".properties");
        }

        this.cheminDonnees = valeur("taskflow.donnees", "TASKFLOW_DONNEES",
                proprietesSysteme, variablesEnvironnement, fichierEnv,
                profil, configurationCommune);

        this.cheminExports = valeur("taskflow.exports", "TASKFLOW_EXPORTS",
                proprietesSysteme, variablesEnvironnement, fichierEnv,
                profil, configurationCommune);

        this.rapportsUrl = valeur("rapports.url", "RAPPORTS_URL",
                proprietesSysteme, variablesEnvironnement, fichierEnv,
                profil, configurationCommune);

        this.rapportsCle = valeur("rapports.cle", "RAPPORTS_CLE",
                proprietesSysteme, variablesEnvironnement, fichierEnv,
                profil, configurationCommune);

        if (rapportsCle == null || rapportsCle.isBlank()) {
            throw new IllegalStateException(
                    "Configuration invalide : la clé rapports.cle est absente ou vide.");
        }
    }

    private static String valeur(String propriete, String variable,
                                 Properties systeme,
                                 Map<String, String> environnement,
                                 Properties fichierEnv,
                                 Properties profil,
                                 Properties commun) {

        String resultat = systeme.getProperty(propriete);
        if (resultat != null && !resultat.isBlank()) {
            return resultat.trim();
        }

        resultat = systeme.getProperty(variable);
        if (resultat != null && !resultat.isBlank()) {
            return resultat.trim();
        }

        resultat = environnement.get(variable);
        if (resultat != null && !resultat.isBlank()) {
            return resultat.trim();
        }

        resultat = fichierEnv.getProperty(variable);
        if (resultat != null && !resultat.isBlank()) {
            return resultat.trim();
        }

        resultat = fichierEnv.getProperty(propriete);
        if (resultat != null && !resultat.isBlank()) {
            return resultat.trim();
        }

        if (profil != null) {
            resultat = profil.getProperty(propriete);
            if (resultat != null && !resultat.isBlank()) {
                return resultat.trim();
            }
        }

        if (commun != null) {
            resultat = commun.getProperty(propriete);
            if (resultat != null && !resultat.isBlank()) {
                return resultat.trim();
            }
        }

        return null;
    }

    private static Properties chargerProperties(String nomFichier) {
        Properties proprietes = new Properties();

        try (InputStream entree = Configuration.class.getClassLoader()
                .getResourceAsStream(nomFichier)) {

            if (entree == null) {
                throw new IllegalStateException(
                        "Fichier de configuration introuvable : " + nomFichier);
            }

            proprietes.load(entree);
            return proprietes;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Impossible de lire le fichier : " + nomFichier, e);
        }
    }

    private static Properties chargerEnv() {
        Properties proprietes = new Properties();
        File fichier = new File(".env");

        if (!fichier.exists()) {
            return proprietes;
        }

        try (FileReader lecteur = new FileReader(fichier)) {
            proprietes.load(lecteur);
            return proprietes;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le fichier .env.", e);
        }
    }

    public String getEnvironnement() {
        return environnement;
    }

    public String getCheminDonnees() {
        return cheminDonnees;
    }

    public String getCheminExports() {
        return cheminExports;
    }

    public String getRapportsUrl() {
        return rapportsUrl;
    }

    public String getRapportsCle() {
        return rapportsCle;
    }
}
