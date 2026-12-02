package ma.youcode.covoiturage.security;

import ma.youcode.covoiturage.repositories.UtilisateurRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return utilisateurRepository.findByEmail(username)
                .map(utilisateur -> User.withUsername(utilisateur.getEmail())
                        .password(utilisateur.getPassword())
                        .roles(utilisateur.getRole().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable"));
    }
}
