
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import ma.est.hotelservices.modele.Notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {

    private NotificationService service;

    @BeforeEach
    void preparer() {
        service = new NotificationService();
    }

    @Test
    void notificationDoitEtreEnregistreeAvecLesBonnesInformations() {
        service.simuler("C01", "Confirmation R01");

        List<Notification> notifications = service.getNotifications();

        assertEquals(1, notifications.size());
        assertEquals("C01", notifications.get(0).getDestinataire());
        assertEquals("Confirmation R01",
                notifications.get(0).getMessage());
    }

    @Test
    void listeNotificationsDoitEtreNonModifiable() {
        service.simuler("C01", "Confirmation R01");

        assertThrows(
                UnsupportedOperationException.class,
                () -> service.getNotifications().clear()
        );
    }
}
