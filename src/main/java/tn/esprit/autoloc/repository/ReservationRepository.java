package tn.esprit.autoloc.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByClientIdClient(Long idClient);

    Page<Reservation> findByClientIdClient(Long idClient, Pageable pageable);

    List<Reservation> findByStatut(StatutReservation statut);

    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.vehicule.idVehicule = :vehiculeId
              AND r.statut IN ('EN_ATTENTE', 'CONFIRMEE')
              AND r.dateDebut <= :dateFin
              AND r.dateFin >= :dateDebut
            """)
    boolean existsOverlappingReservation(@Param("vehiculeId") Long vehiculeId,
                                         @Param("dateDebut") LocalDate dateDebut,
                                         @Param("dateFin") LocalDate dateFin);

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.statut = tn.esprit.autoloc.domain.StatutReservation.CONFIRMEE
              AND r.dateFin < :dateReference
            """)
    List<Reservation> findReservationsExpirees(@Param("dateReference") LocalDate dateReference);
}
