package ma.youcode.covoiturage.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.youcode.covoiturage.dtos.requests.ConducteurRequest;
import ma.youcode.covoiturage.dtos.requests.PassagerRequest;
import ma.youcode.covoiturage.dtos.responses.ConducteurResponse;
import ma.youcode.covoiturage.dtos.responses.PassagerResponse;
import ma.youcode.covoiturage.services.ConducteurService;
import ma.youcode.covoiturage.services.PassagerService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final ConducteurService conducteurService;
    private final PassagerService passagerService;

    @PostMapping("/register/conducteur")
    @ResponseStatus(HttpStatus.CREATED)
    public ConducteurResponse registerConducteur(@Valid @RequestBody ConducteurRequest request) {
        return conducteurService.create(request);
    }

    @PostMapping("/register/passager")
    @ResponseStatus(HttpStatus.CREATED)
    public PassagerResponse registerPassager(@Valid @RequestBody PassagerRequest request) {
        return passagerService.create(request);
    }
}
