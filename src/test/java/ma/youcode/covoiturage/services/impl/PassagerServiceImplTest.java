package ma.youcode.covoiturage.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ma.youcode.covoiturage.dtos.requests.PassagerRequest;
import ma.youcode.covoiturage.dtos.responses.PassagerResponse;
import ma.youcode.covoiturage.entities.Passager;
import ma.youcode.covoiturage.enums.Role;
import ma.youcode.covoiturage.exceptions.ConflictException;
import ma.youcode.covoiturage.mappers.PassagerMapper;
import ma.youcode.covoiturage.mappers.ReservationMapper;
import ma.youcode.covoiturage.repositories.PassagerRepository;
import ma.youcode.covoiturage.repositories.UtilisateurRepository;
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
class PassagerServiceImplTest {

    @Mock
    private PassagerRepository passagerRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private PassagerMapper passagerMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private final BCryptPasswordEncoder bcryptPasswordEncoder = new BCryptPasswordEncoder();

    @Mock
    private ReservationMapper reservationMapper;

    @InjectMocks
    private PassagerServiceImpl passagerService;

    private PassagerRequest request;

    @BeforeEach
    void setUp() {
        request = new PassagerRequest();
        request.setNom("Hasani");
        request.setPrenom("Mouhssin");
        request.setEmail("passager@example.com");
        request.setPassword("password123");
        request.setTelephone("0698765432");
    }

    @Test
    void createValidPassagerHashesPasswordAndReturnsResponseWithoutPassword() {
        Passager passager = new Passager();
        PassagerResponse response = new PassagerResponse();
        response.setId(1L);
        response.setEmail(request.getEmail());

        when(utilisateurRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passagerRepository.existsByTelephone(request.getTelephone())).thenReturn(false);
        when(passagerMapper.toEntity(request)).thenReturn(passager);
        when(passwordEncoder.encode(request.getPassword()))
                .thenAnswer(invocation -> bcryptPasswordEncoder.encode(invocation.getArgument(0)));
        when(passagerRepository.save(passager)).thenReturn(passager);
        when(passagerMapper.toResponse(passager)).thenReturn(response);

        PassagerResponse result = passagerService.create(request);

        ArgumentCaptor<Passager> savedCaptor = ArgumentCaptor.forClass(Passager.class);
        verify(passagerRepository).save(savedCaptor.capture());
        Passager saved = savedCaptor.getValue();

        assertTrue(saved.getPassword().startsWith("$2a$"));
        assertTrue(bcryptPasswordEncoder.matches(request.getPassword(), saved.getPassword()));
        assertEquals(Role.PASSAGER, saved.getRole());
        assertEquals(response, result);
        assertEquals(request.getEmail(), result.getEmail());
    }

    @Test
    void createPassagerWithExistingEmailThrowsConflict() {
        when(utilisateurRepository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(ConflictException.class, () -> passagerService.create(request));

        verify(passagerRepository, never()).save(any(Passager.class));
        verify(passwordEncoder, never()).encode(any(String.class));
    }
}
