package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    private static final long SEUIL_LENTEUR_MS = 500L;

    @Around("execution(* tn.esprit.autoloc.service..*.*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long durationMs = System.currentTimeMillis() - start;
            String methode = joinPoint.getSignature().getDeclaringType().getSimpleName()
                    + "." + joinPoint.getSignature().getName() + "()";
            if (durationMs > SEUIL_LENTEUR_MS) {
                log.warn("[AOP-PERF] Exécution lente détectée sur {} : {} ms", methode, durationMs);
            } else {
                log.debug("[AOP-PERF] {} exécutée en {} ms", methode, durationMs);
            }
        }
    }
}
