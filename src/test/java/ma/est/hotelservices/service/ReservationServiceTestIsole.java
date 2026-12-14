
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTestIsole {

    @Mock
    private DisponibiliteService mockDispo;

    @Mock
    private NotificationService mockNotif;

    private ReservationService service;

    private Chambre chambre;
    private Demande demande;

    @BeforeEach
    void prepare() {
        service = new ReservationService(mockDispo, mockNotif);

        chambre = new Chambre("101", 2);

        demande = new Demande(
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 18),
                2
        );
    }

    // Test de référence : réservation réussie
    @Test
    void reservationReussie_declencheUneNotification() {

        when(mockDispo.disponible(chambre, demande, service.getReservations()))
                .thenReturn(true);

        Reservation resultat = service.reserver(chambre, demande, "C01");

        assertNotNull(resultat);

        assertEquals(1, service.getReservations().size());

        verify(mockNotif, times(1))
                .simuler(eq("C01"), contains("Réservation confirmée"));
    }

    // Scénario A : réservation refusée
    @Test
    void reservationRefusee_neDeclencheAucuneNotification() {

        when(mockDispo.disponible(chambre, demande, service.getReservations()))
                .thenReturn(false);

        Reservation resultat = service.reserver(chambre, demande, "C01");

        assertNull(resultat);

        assertTrue(service.getReservations().isEmpty());

        verify(mockNotif, never()).simuler(anyString(), anyString());
    }

    // Scénario B : annulation réussie
    @Test
    void annulationReussie_declencheNotificationAnnulation() {

        when(mockDispo.disponible(chambre, demande, service.getReservations()))
                .thenReturn(true);

        Reservation reservation = service.reserver(chambre, demande, "C01");

        assertNotNull(reservation);

        boolean annulee = service.annuler(
                reservation.getId(), "C01", false
        );

        assertTrue(annulee);

        verify(mockNotif, times(2)).simuler(eq("C01"), anyString());

        verify(mockNotif).simuler(
                eq("C01"), contains("annulée")
        );
    }
}
