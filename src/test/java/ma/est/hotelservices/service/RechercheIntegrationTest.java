
package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RechercheIntegrationTest {

    private DisponibiliteService disponibiliteService;
    private NotificationService notificationService;
    private ReservationService reservationService;
    private RechercheService rechercheService;

    private List<Chambre> catalogue;

    @BeforeEach
    void setUp() {
        disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();

        reservationService = new ReservationService(
                disponibiliteService,
                notificationService
        );

        rechercheService = new RechercheService();

        catalogue = Arrays.asList(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4),
                new Chambre("CH103", 2)
        );
    }

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {

        // Réservation de CH101 par le client C01
        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2
        );

        Reservation reservation = reservationService.reserver(
                catalogue.get(0),
                demandeReservation,
                "C01"
        );

        assertNotNull(reservation);

        // Recherche pour 2 personnes pendant une période qui chevauche
        // la réservation de CH101
        Demande demandeDeuxPersonnes = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                2
        );

        List<Chambre> resultatDeuxPersonnes =
                rechercheService.rechercher(
                        catalogue,
                        demandeDeuxPersonnes,
                        reservationService.getReservations(),
                        disponibiliteService
                );

        assertEquals(2, resultatDeuxPersonnes.size());
        assertTrue(resultatDeuxPersonnes.contains(catalogue.get(1)));
        assertTrue(resultatDeuxPersonnes.contains(catalogue.get(2)));
        assertFalse(resultatDeuxPersonnes.contains(catalogue.get(0)));

        // Recherche pour 3 personnes : seule CH102 a une capacité suffisante
        Demande demandeTroisPersonnes = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                3
        );

        List<Chambre> resultatTroisPersonnes =
                rechercheService.rechercher(
                        catalogue,
                        demandeTroisPersonnes,
                        reservationService.getReservations(),
                        disponibiliteService
                );

        assertEquals(1, resultatTroisPersonnes.size());
        assertTrue(resultatTroisPersonnes.contains(catalogue.get(1)));
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {

        // Réserver CH101
        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2
        );

        Reservation reservation = reservationService.reserver(
                catalogue.get(0),
                demandeReservation,
                "C01"
        );

        assertNotNull(reservation);

        // Rechercher pendant la période déjà réservée
        Demande demandeRecherche = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4),
                2
        );

        List<Chambre> resultatAvantAnnulation =
                rechercheService.rechercher(
                        catalogue,
                        demandeRecherche,
                        reservationService.getReservations(),
                        disponibiliteService
                );

        assertEquals(2, resultatAvantAnnulation.size());
        assertFalse(resultatAvantAnnulation.contains(catalogue.get(0)));

        // Annuler la réservation
        boolean annulee = reservationService.annuler(
                reservation.getId(),
                "C01",
                false
        );

        assertTrue(annulee);

        // Rechercher à nouveau après l'annulation
        List<Chambre> resultatApresAnnulation =
                rechercheService.rechercher(
                        catalogue,
                        demandeRecherche,
                        reservationService.getReservations(),
                        disponibiliteService
                );

        assertEquals(3, resultatApresAnnulation.size());
        assertTrue(resultatApresAnnulation.contains(catalogue.get(0)));
        assertTrue(resultatApresAnnulation.contains(catalogue.get(1)));
        assertTrue(resultatApresAnnulation.contains(catalogue.get(2)));
    }
}
