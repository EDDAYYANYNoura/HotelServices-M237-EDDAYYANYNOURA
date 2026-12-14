
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {

    private ReservationService service;
    private NotificationService notificationService;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    @Test
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        assertNotNull(reservation);

        assertAll(
                () -> assertNotNull(reservation.getId()),
                () -> assertEquals("C01", reservation.getIdClient()),
                () -> assertEquals("CH101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut()),
                () -> assertEquals(1, service.getReservations().size()),
                () -> assertEquals(1, notificationService.getNotifications().size()),
                () -> assertEquals("C01", notificationService.getNotifications().get(0)
                        .getDestinataire())
        );
    }

    @Test
    void reservationEnConflitNeDoitPasEtreAjoutee() {
        service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.reserver(chambre, demande(8, 12, 2), "C02");

        assertNull(resultat);
        assertEquals(1, service.getReservations().size());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    void identifiantClientVideDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), " "));

        assertEquals(0, service.getReservations().size());
    }

    @Test
    void identifiantClientNullDoitEtreRefuse() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande(5, 10, 2), null));

        assertEquals(0, service.getReservations().size());
    }

    @Test
    void clientNeDoitPasAnnulerLaReservationDunAutreClient() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C02", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut());
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    void proprietaireDoitPouvoirConsulterSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C01", false);

        assertSame(reservation, resultat);
    }

    @Test
    void autreClientNeDoitPasConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "C02", false);

        assertNull(resultat);
    }

    @Test
    void receptionDoitPouvoirConsulterLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        Reservation resultat = service.consulter(reservation.getId(), "REC01", true);

        assertSame(reservation, resultat);
    }

    @Test
    void identifiantInexistantNeDoitPasEtreConsulte() {
        assertNull(service.consulter("R99", "C01", false));

        service.reserver(chambre, demande(5, 10, 2), "C01");

        assertNull(service.consulter("R99", "C01", false));
    }

    @Test
    void proprietaireDoitPouvoirAnnulerSaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertAll(
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, reservation.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    void receptionDoitPouvoirAnnulerLaReservation() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        boolean resultat = service.annuler(reservation.getId(), "REC01", true);

        assertTrue(resultat);
        assertEquals(StatutReservation.ANNULEE, reservation.getStatut());
        assertEquals(2, notificationService.getNotifications().size());
    }

    @Test
    void reservationDejaAnnuleeNeDoitPasEtreAnnuleeUneDeuxiemeFois() {
        Reservation reservation = service.reserver(chambre, demande(5, 10, 2), "C01");

        service.annuler(reservation.getId(), "C01", false);
        int nombreNotifications = notificationService.getNotifications().size();

        boolean resultat = service.annuler(reservation.getId(), "C01", false);

        assertFalse(resultat);
        assertEquals(StatutReservation.ANNULEE, reservation.getStatut());
        assertEquals(nombreNotifications, notificationService.getNotifications().size());
    }

    @Test
    void identifiantInexistantNeDoitPasEtreAnnule() {
        assertFalse(service.annuler("R99", "C01", false));

        service.reserver(chambre, demande(5, 10, 2), "C01");

        assertFalse(service.annuler("R99", "C01", false));
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart),
                personnes
        );
    }
}
