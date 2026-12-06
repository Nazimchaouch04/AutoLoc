package tn.esprit.autoloc.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tn.esprit.autoloc.exception.UnauthorizedRoleException;

import java.util.Arrays;

/**
 * Contrôle d'accès par rôle sur les opérations sensibles annotées avec @RequireRole.
 * Vérifie l'en-tête HTTP X-User-Role lorsqu'il est présent dans la requête.
 */
@Slf4j
@Aspect
@Component
public class RoleCheckAspect {

    public static final String HEADER_USER_ROLE = "X-User-Role";

    @Before("@annotation(requireRole)")
    public void checkRole(JoinPoint joinPoint, RequireRole requireRole) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        String userRole = request.getHeader(HEADER_USER_ROLE);
        if (userRole == null || userRole.isBlank()) {
            return;
        }

        boolean authorized = Arrays.stream(requireRole.value())
                .anyMatch(allowed -> allowed.equalsIgnoreCase(userRole.trim()));
        if (!authorized) {
            String methodName = joinPoint.getSignature().getName();
            log.warn("[AOP-SECURITY] Accès refusé à {} pour le rôle '{}'. Rôles requis : {}",
                    methodName, userRole, Arrays.toString(requireRole.value()));
            throw new UnauthorizedRoleException(
                    "Rôle '" + userRole + "' non autorisé pour l'opération '" + methodName + "'.");
        }
    }
}
