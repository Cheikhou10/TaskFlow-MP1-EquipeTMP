
package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ExportateurExcelTest {

    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("Ne pas exporter lorsque la liste est nulle")
    void listeNulle() {
        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.xlsx");

        // Act
        ExportateurExcel.exporter(null, fichier.toString());

        // Assert
        assertFalse(Files.exists(fichier));
    }

    @Test
    @DisplayName("Ne pas exporter lorsque la liste est vide")
    void listeVide() {
        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.xlsx");

        // Act
        ExportateurExcel.exporter(List.of(), fichier.toString());

        // Assert
        assertFalse(Files.exists(fichier));
    }

    @Test
    @DisplayName("Refuser un dossier inexistant")
    void dossierInexistant() {
        // Arrange
        Tache tache = new Tache(1, "Tester Excel");
        Path fichier = dossierTemporaire
                .resolve("dossier-inexistant/taches.xlsx");

        // Act
        ExportateurExcel.exporter(List.of(tache), fichier.toString());

        // Assert
        assertFalse(Files.exists(fichier));
    }

    @Test
    @DisplayName("Refuser une extension autre que xlsx")
    void extensionInvalide() {
        // Arrange
        Tache tache = new Tache(1, "Tester Excel");
        Path fichier = dossierTemporaire.resolve("taches.txt");

        // Act
        ExportateurExcel.exporter(List.of(tache), fichier.toString());

        // Assert
        assertFalse(Files.exists(fichier));
    }

    @Test
    @DisplayName("Exporter les tâches et vérifier le contenu du fichier Excel")
    void exporterTachesAvecEtSansEcheance() throws Exception {
        // Arrange
        Tache premiereTache = new Tache(1, "Tâche sans échéance");

        Tache deuxiemeTache = new Tache(2, "Tâche avec échéance");
        deuxiemeTache.setPriorite(Priorite.ELEVEE);
        deuxiemeTache.setEcheance(LocalDate.of(2026, 12, 15));
        deuxiemeTache.setStatut(Statut.TERMINEE);

        List<Tache> taches = List.of(premiereTache, deuxiemeTache);
        Path fichier = dossierTemporaire.resolve("taches.xlsx");

        // Act
        ExportateurExcel.exporter(taches, fichier.toString());

        // Assert
        assertTrue(Files.exists(fichier));
        assertTrue(Files.size(fichier) > 0);

        try (Workbook classeur = WorkbookFactory.create(fichier.toFile())) {

            Sheet feuille = classeur.getSheet("Taches");

            assertNotNull(feuille);

            // Vérifier les en-têtes
            Row entetes = feuille.getRow(0);
            assertEquals("ID", entetes.getCell(0).getStringCellValue());
            assertEquals("Titre", entetes.getCell(1).getStringCellValue());
            assertEquals("Priorite", entetes.getCell(2).getStringCellValue());
            assertEquals("Echeance", entetes.getCell(3).getStringCellValue());
            assertEquals("Statut", entetes.getCell(4).getStringCellValue());

            // Vérifier la première tâche
            Row ligne1 = feuille.getRow(1);

            assertEquals(1, ligne1.getCell(0).getNumericCellValue());
            assertEquals("Tâche sans échéance",
                    ligne1.getCell(1).getStringCellValue());
            assertEquals("Normale",
                    ligne1.getCell(2).getStringCellValue());
            assertEquals("Aucune",
                    ligne1.getCell(3).getStringCellValue());
            assertEquals("A faire",
                    ligne1.getCell(4).getStringCellValue());

            // Vérifier la deuxième tâche
            Row ligne2 = feuille.getRow(2);

            assertEquals(2, ligne2.getCell(0).getNumericCellValue());
            assertEquals("Tâche avec échéance",
                    ligne2.getCell(1).getStringCellValue());
            assertEquals("Elevee",
                    ligne2.getCell(2).getStringCellValue());
            assertEquals("2026-12-15",
                    ligne2.getCell(3).getStringCellValue());
            assertEquals("Terminee",
                    ligne2.getCell(4).getStringCellValue());
        }
    }

    @Test
    @DisplayName("Gérer une erreur lors de la création du fichier Excel")
    void erreurCreationFichier() throws Exception {
        // Arrange
        Tache tache = new Tache(1, "Tester une erreur");

        Path cheminDossier = dossierTemporaire.resolve("destination.xlsx");
        Files.createDirectory(cheminDossier);

        // Act
        ExportateurExcel.exporter(
                List.of(tache), cheminDossier.toString());

        // Assert
        assertTrue(Files.isDirectory(cheminDossier));
    }
}
