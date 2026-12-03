package ma.youcode.covoiturage.controllers;

import java.util.List;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import ma.youcode.covoiturage.dtos.requests.ReservationRequest;
import ma.youcode.covoiturage.dtos.responses.ReservationResponse;
import ma.youcode.covoiturage.services.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reservations")
@Tag(name = "Reservation", description = "API pour gérer les réservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PreAuthorize("hasRole('PASSAGER')")
    @PostMapping
    @Operation(
            summary = "Créer une réservation",
            description = "Crée une réservation pour un passager sur un segment de trajet.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou places indisponibles"),
            @ApiResponse(responseCode = "404", description = "Passager, trajet ou point d'arrêt introuvable"),
            @ApiResponse(responseCode = "409", description = "Réservation impossible"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        return reservationService.create(request);
    }

    @PreAuthorize("hasRole('PASSAGER')")
    @GetMapping("/{id}")
    public ReservationResponse findById(@PathVariable Long id) {
        return reservationService.findById(id);
    }

    @PreAuthorize("hasRole('PASSAGER')")
    @GetMapping(params = "passagerId")
    @Operation(
            summary = "Consulter les réservations d'un passager",
            description = "Retourne toutes les réservations associées au passager indiqué.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservations récupérées avec succès"),
            @ApiResponse(responseCode = "404", description = "Passager introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.OK)
    public List<ReservationResponse> findByPassagerId(@RequestParam Long passagerId) {
        return reservationService.findByPassagerId(passagerId);
    }

    @PreAuthorize("hasRole('PASSAGER')")
    @PatchMapping("/{id}/annuler")
    @Operation(
            summary = "Annuler une réservation",
            description = "Annule la réservation indiquée lorsque les conditions d'annulation sont respectées.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation annulée avec succès"),
            @ApiResponse(responseCode = "400", description = "Annulation impossible après le délai autorisé"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable"),
            @ApiResponse(responseCode = "409", description = "Réservation déjà annulée"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.OK)
    public ReservationResponse annuler(@PathVariable Long id) {
        return reservationService.annuler(id);
    }
}
