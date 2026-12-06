package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.AutoLocMapper;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
@Tag(name = "Réservations", description = "Création, confirmation, annulation et clôture des réservations")
public class ReservationRestController {

    private final IReservationService reservationService;
    private final AutoLocMapper mapper;

    @GetMapping("/retrieve-all-reservations")
    @Operation(summary = "Lister toutes les réservations")
    public List<ReservationResponseDTO> getReservations() {
        return reservationService.retrieveAllReservations().stream()
                .map(mapper::toDto)
                .toList();
    }

    @GetMapping("/retrieve-reservation/{reservation-id}")
    @Operation(summary = "Consulter une réservation par son identifiant")
    public ReservationResponseDTO retrieveReservation(@PathVariable("reservation-id") Long reservationId) {
        return mapper.toDto(reservationService.retrieveReservation(reservationId));
    }

    @PostMapping("/add-reservation")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une réservation pour un client et un véhicule")
    public ReservationResponseDTO addReservation(@Valid @RequestBody ReservationRequestDTO dto) {
        Reservation reservation = mapper.toEntity(dto);
        return mapper.toDto(reservationService.creerReservation(dto.clientId(), dto.vehiculeId(), reservation));
    }

    @PutMapping("/{reservation-id}/confirmer")
    @Operation(summary = "Confirmer une réservation en attente")
    public ReservationResponseDTO confirmerReservation(@PathVariable("reservation-id") Long reservationId) {
        return mapper.toDto(reservationService.confirmerReservation(reservationId));
    }

    @PutMapping("/{reservation-id}/annuler")
    @Operation(summary = "Annuler une réservation")
    public ReservationResponseDTO annulerReservation(@PathVariable("reservation-id") Long reservationId) {
        return mapper.toDto(reservationService.annulerReservation(reservationId));
    }

    @PutMapping("/{reservation-id}/terminer")
    @Operation(summary = "Marquer une réservation confirmée comme terminée")
    public ReservationResponseDTO terminerReservation(@PathVariable("reservation-id") Long reservationId) {
        return mapper.toDto(reservationService.terminerReservation(reservationId));
    }

    @DeleteMapping("/remove-reservation/{reservation-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer une réservation")
    public void removeReservation(@PathVariable("reservation-id") Long reservationId) {
        reservationService.removeReservation(reservationId);
    }

    @PutMapping("/modify-reservation/{reservation-id}")
    @Operation(summary = "Modifier les dates d'une réservation")
    public ReservationResponseDTO modifyReservation(@PathVariable("reservation-id") Long reservationId,
                                                    @Valid @RequestBody ReservationRequestDTO dto) {
        Reservation reservation = mapper.toEntity(dto);
        reservation.setIdReservation(reservationId);
        return mapper.toDto(reservationService.modifyReservation(reservation));
    }
}
