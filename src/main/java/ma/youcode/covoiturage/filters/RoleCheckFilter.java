package ma.youcode.covoiturage.filters;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class RoleCheckFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (isAuthenticatedUser(authentication)
                && (!hasSupportedRole(authentication)
                || requiresConducteurRole(request)
                && !hasRole(authentication, "ROLE_CONDUCTEUR")
                || requiresPassagerRole(request)
                && !hasRole(authentication, "ROLE_PASSAGER"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Le rôle de l'utilisateur ne permet pas cet accès");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAuthenticatedUser(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private boolean requiresConducteurRole(HttpServletRequest request) {
        String path = request.getRequestURI();

        boolean conducteurEndpoint = path.equals("/api/v1/conducteurs")
                || path.startsWith("/api/v1/conducteurs/");

        boolean vehiculeEndpoint = path.equals("/api/v1/vehicules")
                || path.startsWith("/api/v1/vehicules/");

        boolean trajetWriteEndpoint = (path.equals("/api/v1/trajets")
                || path.startsWith("/api/v1/trajets/"))
                && (request.getMethod().equals("POST")
                || request.getMethod().equals("PATCH"));

        return conducteurEndpoint || vehiculeEndpoint || trajetWriteEndpoint;
    }

    private boolean requiresPassagerRole(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.equals("/api/v1/passagers")
                || path.startsWith("/api/v1/passagers/")
                || path.equals("/api/v1/reservations")
                || path.startsWith("/api/v1/reservations/");
    }

    private boolean hasRole(Authentication authentication, String expectedRole) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(expectedRole::equals);
    }

    private boolean hasSupportedRole(Authentication authentication) {
        return hasRole(authentication, "ROLE_PASSAGER")
                || hasRole(authentication, "ROLE_CONDUCTEUR");
    }
}
