
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

class ReservationIntegrationTest {

    private DisponibiliteService dispo;
    private NotificationService notif;
    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        dispo = new DisponibiliteService();
        notif = new NotificationService();
        reservationService = new ReservationService(dispo, notif);
    }

    // Test de référence
    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {

        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15), 2
        );

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14), 2
        );

        Reservation r1 = reservationService.reserver(
                ch101, demandeC01, "C01"
        );

        Reservation r2 = reservationService.reserver(
                ch101, demandeC02, "C02"
        );

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    // Scénario A : libération après annulation
    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {

        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15), 2
        );

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14), 2
        );

        Reservation r1 = reservationService.reserver(
                ch101, demandeC01, "C01"
        );

        Reservation refus = reservationService.reserver(
                ch101, demandeC02, "C02"
        );

        assertNotNull(r1);
        assertNull(refus);

        boolean annulee = reservationService.annuler(
                r1.getId(), "C01", false
        );

        assertTrue(annulee);

        Reservation r2 = reservationService.reserver(
                ch101, demandeC02, "C02"
        );

        assertNotNull(r2);
        assertEquals(2, reservationService.getReservations().size());
        assertEquals(3, notif.getNotifications().size());
    }

    // Scénario B : consultation client et réception
    @Test
    void consultationClient_filtreUniquementSesReservations() {

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        Demande periode1 = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5), 2
        );

        Demande periode2 = new Demande(
                LocalDate.of(2027, 8, 6),
                LocalDate.of(2027, 8, 10), 2
        );

        Demande periode3 = new Demande(
                LocalDate.of(2027, 8, 11),
                LocalDate.of(2027, 8, 15), 2
        );

        Reservation r1 = reservationService.reserver(
                ch101, periode1, "C01"
        );

        Reservation r2 = reservationService.reserver(
                ch102, periode2, "C01"
        );

        Reservation r3 = reservationService.reserver(
                ch102, periode3, "C02"
        );

        assertAll(
                () -> assertNotNull(r1),
                () -> assertNotNull(r2),
                () -> assertNotNull(r3)
        );

        // C01 peut consulter ses deux réservations
        assertNotNull(reservationService.consulter(
                r1.getId(), "C01", false
        ));

        assertNotNull(reservationService.consulter(
                r2.getId(), "C01", false
        ));

        // C01 ne peut pas consulter la réservation de C02
        assertNull(reservationService.consulter(
                r3.getId(), "C01", false
        ));

        // C02 peut consulter sa réservation
        assertNotNull(reservationService.consulter(
                r3.getId(), "C02", false
        ));

        // La réception peut consulter les trois réservations
        assertNotNull(reservationService.consulter(
                r1.getId(), "RECEPTION", true
        ));

        assertNotNull(reservationService.consulter(
                r2.getId(), "RECEPTION", true
        ));

        assertNotNull(reservationService.consulter(
                r3.getId(), "RECEPTION", true
        ));

        assertEquals(3, reservationService.getReservations().size());
    }
}
