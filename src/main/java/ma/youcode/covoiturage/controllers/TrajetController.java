package ma.youcode.covoiturage.controllers;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import ma.youcode.covoiturage.dtos.requests.TrajetRequest;
import ma.youcode.covoiturage.dtos.responses.PointArretResponse;
import ma.youcode.covoiturage.dtos.responses.ReservationResponse;
import ma.youcode.covoiturage.dtos.responses.TrajetResponse;
import ma.youcode.covoiturage.services.TrajetService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trajets")
@Tag (name = "Trajet", description = "API pour gérer les trajets")
public class TrajetController {

    private final TrajetService trajetService;

    @PreAuthorize("hasRole('CONDUCTEUR')")
    @PostMapping
    @Operation(
            summary = "Publier un trajet",
            description = "Crée et publie un trajet avec son véhicule, ses places proposées et ses points d'arrêt ordonnés.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Trajet créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou points d'arrêt incohérents"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "409", description = "Règle métier violée"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.CREATED)
    public TrajetResponse create(@Valid @RequestBody TrajetRequest request) {
        return trajetService.create(request);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consulter un trajet",
            description = "Retourne le détail d'un trajet à partir de son identifiant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trajet récupéré avec succès"),
            @ApiResponse(responseCode = "404", description = "Trajet introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.OK)
    public TrajetResponse findById(@PathVariable Long id) {
        return trajetService.findById(id);
    }


    
    @PreAuthorize("hasRole('CONDUCTEUR')")
    @GetMapping(params = "conducteurId")
    @Operation(
            summary = "Lister les trajets d'un conducteur",
            description = "Retourne les trajets associés au conducteur indiqué.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des trajets récupérée avec succès"),
            @ApiResponse(responseCode = "404", description = "Conducteur introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.OK)
    public List<TrajetResponse> findByConducteurId(@RequestParam Long conducteurId) {
        return trajetService.findByConducteurId(conducteurId);
    }

    @GetMapping("/{id}/points-arret")
    @Operation(
            summary = "Consulter les points d'arrêt d'un trajet",
            description = "Retourne les points d'arrêt ordonnés du trajet indiqué.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Points d'arrêt récupérés avec succès"),
            @ApiResponse(responseCode = "404", description = "Trajet introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.OK)
    public List<PointArretResponse> findPointsArret(@PathVariable Long id) {
        return trajetService.findPointsArret(id);
    }

    @PreAuthorize("hasRole('CONDUCTEUR')")
    @GetMapping("/{id}/reservations")
    @Operation(
            summary = "Consulter les réservations d'un trajet",
            description = "Retourne les réservations associées au trajet indiqué.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservations récupérées avec succès"),
            @ApiResponse(responseCode = "404", description = "Trajet introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.OK)
    public List<ReservationResponse> findReservations(@PathVariable Long id) {
        return trajetService.findReservations(id);
    }

    @GetMapping("/recherche")
    @Operation(
            summary = "Rechercher des trajets",
            description = "Recherche des trajets disponibles selon les villes, la date, le nombre de places et le prix maximal, avec pagination.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Résultats de recherche récupérés avec succès"),
            @ApiResponse(responseCode = "400", description = "Paramètres de recherche invalides"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.OK)
    public Page<TrajetResponse> search(
            @RequestParam String villeDepart,
            @RequestParam String villeArrivee,
            @RequestParam LocalDate date,
            @RequestParam Integer nombrePlaces,
            @RequestParam Double prixMax,
            @PageableDefault(size = 10) Pageable pageable) {
        return trajetService.search(
                villeDepart, villeArrivee, date, nombrePlaces, prixMax, pageable);
    }

    @PreAuthorize("hasRole('CONDUCTEUR')")
    @PatchMapping("/{id}/terminer")
    public TrajetResponse terminer(@PathVariable Long id) {
        return trajetService.terminer(id);
    }

    @PreAuthorize("hasRole('CONDUCTEUR')")
    @PatchMapping("/{id}/annuler")
    @Operation(
            summary = "Annuler un trajet",
            description = "Annule un trajet publié et les réservations qui lui sont associées.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Trajet annulé avec succès"),
            @ApiResponse(responseCode = "400", description = "Annulation impossible selon l'état ou l'heure du trajet"),
            @ApiResponse(responseCode = "404", description = "Trajet introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur")
    })
    @ResponseStatus(HttpStatus.OK)
    public TrajetResponse annuler(@PathVariable Long id) {
        return trajetService.annuler(id);
    }
}
