package ma.youcode.covoiturage.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ma.youcode.covoiturage.dtos.requests.ConducteurRequest;
import ma.youcode.covoiturage.dtos.responses.ConducteurResponse;
import ma.youcode.covoiturage.entities.Conducteur;
import ma.youcode.covoiturage.enums.Role;
import ma.youcode.covoiturage.exceptions.ConflictException;
import ma.youcode.covoiturage.mappers.ConducteurMapper;
import ma.youcode.covoiturage.mappers.TrajetMapper;
import ma.youcode.covoiturage.mappers.VehiculeMapper;
import ma.youcode.covoiturage.repositories.ConducteurRepository;
import ma.youcode.covoiturage.repositories.TrajetRepository;
import ma.youcode.covoiturage.repositories.UtilisateurRepository;
import ma.youcode.covoiturage.repositories.VehiculeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class ConducteurServiceImplTest {

    @Mock
    private ConducteurRepository conducteurRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private ConducteurMapper conducteurMapper;

    @Mock
    private VehiculeRepository vehiculeRepository;

    @Mock
    private VehiculeMapper vehiculeMapper;

    @Mock
    private TrajetRepository trajetRepository;

    @Mock
    private TrajetMapper trajetMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private final BCryptPasswordEncoder bcryptPasswordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private ConducteurServiceImpl conducteurService;

    private ConducteurRequest request;

    @BeforeEach
    void setUp() {
        request = new ConducteurRequest();
        request.setNom("El Amrani");
        request.setPrenom("Yassine");
        request.setEmail("conducteur@example.com");
        request.setPassword("password123");
        request.setTelephone("0612345678");
        request.setNumeroPermis("PERMIS-123");
    }

    @Test
    void createValidConducteurHashesPasswordAndDoesNotExposeIt() {
        Conducteur conducteur = new Conducteur();
        ConducteurResponse response = new ConducteurResponse();
        response.setId(1L);
        response.setEmail(request.getEmail());

        when(utilisateurRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(conducteurRepository.existsByTelephone(request.getTelephone())).thenReturn(false);
        when(conducteurRepository.existsByNumeroPermis(request.getNumeroPermis())).thenReturn(false);
        when(conducteurMapper.toEntity(request)).thenReturn(conducteur);
        when(passwordEncoder.encode(request.getPassword()))
                .thenAnswer(invocation -> bcryptPasswordEncoder.encode(invocation.getArgument(0)));
        when(conducteurRepository.save(conducteur)).thenReturn(conducteur);
        when(conducteurMapper.toResponse(conducteur)).thenReturn(response);

        ConducteurResponse result = conducteurService.create(request);

        ArgumentCaptor<Conducteur> savedCaptor = ArgumentCaptor.forClass(Conducteur.class);
        verify(conducteurRepository).save(savedCaptor.capture());
        Conducteur saved = savedCaptor.getValue();

        assertTrue(saved.getPassword().startsWith("$2a$"));
        assertTrue(bcryptPasswordEncoder.matches(request.getPassword(), saved.getPassword()));
        assertEquals(Role.CONDUCTEUR, saved.getRole());
        assertEquals(response, result);
        assertEquals(request.getEmail(), result.getEmail());
        assertNotNull(saved.getPassword());
    }

    @Test
    void createConducteurWithExistingEmailThrowsConflict() {
        when(utilisateurRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(ConflictException.class, () -> conducteurService.create(request));

        verify(conducteurRepository, never()).save(any(Conducteur.class));
        verify(passwordEncoder, never()).encode(any(String.class));
    }
}
