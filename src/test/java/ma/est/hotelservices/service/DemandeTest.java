
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Demande;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    void arriveeNulleDoitRetournerFalse() {
        Demande demande = new Demande(
                null,
                LocalDate.of(2027, 6, 10),
                2
        );

        assertFalse(demande.datesValides());
    }

    @Test
    void departNulDoitRetournerFalse() {
        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                null,
                2
        );

        assertFalse(demande.datesValides());
    }

    @Test
    void arriveeAvantDepartDoitRetournerTrue() {
        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 10),
                2
        );

        assertTrue(demande.datesValides());
    }

    @Test
    void arriveeApresOuEgaleDepartDoitRetournerFalse() {
        Demande arriveeApres = new Demande(
                LocalDate.of(2027, 6, 12),
                LocalDate.of(2027, 6, 10),
                2
        );

        Demande arriveeEgale = new Demande(
                LocalDate.of(2027, 6, 10),
                LocalDate.of(2027, 6, 10),
                2
        );

        assertFalse(arriveeApres.datesValides());
        assertFalse(arriveeEgale.datesValides());
    }
}
