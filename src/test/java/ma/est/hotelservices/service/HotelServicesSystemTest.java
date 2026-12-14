
package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HotelServicesSystemTest {

    private DisponibiliteService disponibiliteService;
    private NotificationService notificationService;
    private ReservationService reservationService;
    private RechercheService rechercheService;

    @BeforeEach
    void setUp() {
        disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        reservationService = new ReservationService(
                disponibiliteService,
                notificationService
        );
        rechercheService = new RechercheService();
    }

    @Test
    void parcoursCompletClientEtReception() {

        // Catalogue de deux chambres
        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );

        // Demande du client
        Demande demande = new Demande(
                LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15),
                2
        );

        // Recherche initiale
        List<Chambre> resultatInitial = rechercheService.rechercher(
                catalogue,
                demande,
                reservationService.getReservations(),
                disponibiliteService
        );

        // C01 réserve CH101
        Reservation r1 = reservationService.reserver(
                catalogue.get(0),
                demande,
                "C01"
        );

        // C02 tente de réserver la même chambre
        Reservation r2 = reservationService.reserver(
                catalogue.get(0),
                demande,
                "C02"
        );

        // La réception annule la réservation de C01
        boolean annulee = reservationService.annuler(
                r1.getId(),
                "RECEPTION",
                true
        );

        // Nouvelle recherche après annulation
        List<Chambre> nouveauResultat = rechercheService.rechercher(
                catalogue,
                demande,
                reservationService.getReservations(),
                disponibiliteService
        );

        assertAll(
                () -> assertEquals(2, resultatInitial.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, nouveauResultat.size()),
                () -> assertEquals(2,
                        notificationService.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );

        // Demande avec dates invalides
        Demande demandeInvalide = new Demande(
                LocalDate.of(2027, 9, 15),
                LocalDate.of(2027, 9, 10),
                4
        );

        List<Chambre> resultatInvalide = rechercheService.rechercher(
                catalogue,
                demandeInvalide,
                reservationService.getReservations(),
                disponibiliteService
        );

        // Demande corrigée pour quatre personnes
        Demande demandeValide = new Demande(
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 14),
                4
        );

        List<Chambre> resultatValide = rechercheService.rechercher(
                catalogue,
                demandeValide,
                reservationService.getReservations(),
                disponibiliteService
        );

        // CH101 est trop petite pour quatre personnes
        Reservation r1 = reservationService.reserver(
                catalogue.get(0),
                demandeValide,
                "C03"
        );

        // CH102 peut accueillir quatre personnes
        Reservation r2 = reservationService.reserver(
                catalogue.get(1),
                demandeValide,
                "C03"
        );

        assertAll(
                () -> assertEquals(0, resultatInvalide.size()),
                () -> assertEquals(1, resultatValide.size()),
                () -> assertTrue(resultatValide.contains(catalogue.get(1))),
                () -> assertNull(r1),
                () -> assertNotNull(r2),
                () -> assertEquals(1,
                        notificationService.getNotifications().size())
        );
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {

        List<Chambre> catalogue = new ArrayList<>();

        // Création de 500 chambres
        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(
                    String.format("CH%03d", i),
                    2
            ));
        }

        Demande demande = new Demande(
                LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5),
                2
        );

        // Création de 200 réservations sur les 200 premières chambres
        for (int i = 0; i < 200; i++) {
            Reservation reservation = reservationService.reserver(
                    catalogue.get(i),
                    demande,
                    "C" + (i + 1)
            );

            assertNotNull(reservation);
        }

        // Recherche avec une limite de 100 millisecondes
        List<Chambre> resultat = assertTimeout(
                Duration.ofMillis(100),
                () -> rechercheService.rechercher(
                        catalogue,
                        demande,
                        reservationService.getReservations(),
                        disponibiliteService
                )
        );

        assertEquals(300, resultat.size());
    }
}
