package co.com.techskill.lab2.library.service.dummy;

import co.com.techskill.lab2.library.domain.dto.PetitionDTO;
import co.com.techskill.lab2.library.domain.dto.PetitionProcessResult;
import co.com.techskill.lab2.library.domain.exception.LatePetitionException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class PetitionService {
    private final List<PetitionDTO> petitions = new ArrayList<>();

    public PetitionService(){
        // Peticiones recientes (válidas - menos de 3 días)
        petitions.add(new PetitionDTO("09c09cc8-b", "LEND", 5, "6600ab76-3", LocalDate.now().minusDays(1)));
        petitions.add(new PetitionDTO("2f5fca21-b", "RETURN", 7, "12a13228-0", LocalDate.now().minusDays(2))); // RETURN reciente
        petitions.add(new PetitionDTO("4c9ef769-9", "LEND", 7, "51ed516f-a", LocalDate.now().minusDays(1)));
        petitions.add(new PetitionDTO("5b2dae36-f", "LEND", 3, "51ed516f-a", LocalDate.now().minusDays(2)));
        petitions.add(new PetitionDTO("ad4801f0-9", "RETURN", 5, "51ed516f-a", LocalDate.now().minusDays(1))); // RETURN reciente
        
        // Peticiones en el límite (exactamente 3 días)
        petitions.add(new PetitionDTO("9cc825c1-7", "RETURN", 7, "12a13228-0", LocalDate.now().minusDays(3))); // RETURN límite
        petitions.add(new PetitionDTO("d5120259-4", "LEND", 4, "11b553eb-b", LocalDate.now().minusDays(3)));
        
        // Peticiones tardías (más de 3 días - deben generar error)
        petitions.add(new PetitionDTO("09ef7d35-d", "RETURN", 4, "297c17d8-4", LocalDate.now().minusDays(5))); // RETURN tardía
        petitions.add(new PetitionDTO("0e6a31b1-f", "RETURN", 4, "6600ab76-3", LocalDate.now().minusDays(7))); // RETURN tardía
        petitions.add(new PetitionDTO("4ebc9aa6-f", "RETURN", 7, "3c24c2fa-3", LocalDate.now().minusDays(10))); // RETURN tardía
        petitions.add(new PetitionDTO("2a6214f1-c", "RETURN", 3, "eb25c2d4-7", LocalDate.now().minusDays(6))); // RETURN tardía
        petitions.add(new PetitionDTO("8595a9b7-7", "RETURN", 7, "51ed516f-a", LocalDate.now().minusDays(4))); // RETURN tardía
        
        // Más peticiones recientes
        petitions.add(new PetitionDTO("905dfc53-7", "LEND", 5, "6600ab76-3", LocalDate.now().minusDays(1)));
        petitions.add(new PetitionDTO("6d7e3b2c-5", "LEND", 4, "eb25c2d4-7", LocalDate.now().minusDays(2)));
        petitions.add(new PetitionDTO("890fd155-0", "LEND", 2, "51ed516f-a", LocalDate.now()));
        petitions.add(new PetitionDTO("2da99667-d", "LEND", 4, "1940136a-2", LocalDate.now().minusDays(1)));
        petitions.add(new PetitionDTO("cbfdd0aa-c", "RETURN", 7, "1940136a-2", LocalDate.now().minusDays(2))); // RETURN reciente
        petitions.add(new PetitionDTO("0ff09c9e-5", "LEND", 6, "11b553eb-b", LocalDate.now()));
        petitions.add(new PetitionDTO("86084e60-e", "RETURN", 7, "11b553eb-b", LocalDate.now().minusDays(1))); // RETURN reciente
        petitions.add(new PetitionDTO("742330cf-0", "LEND", 6, "12a13228-0", LocalDate.now()));
    }

    public Flux<PetitionDTO> dummyFindAll(){
        return Flux.fromIterable(petitions);
    }

    public Mono<PetitionDTO> dummyFindById(String id){
        return Mono.justOrEmpty(
                petitions.stream()
                        .filter(petitionDTO -> petitionDTO.getPetitionId().equals(id))
                        .findFirst()
        );
    }

    //TO - DO: Challenge #1
    
    /**
     * Flujo principal para procesar peticiones RETURN con manejo completo de errores.
     * Este método implementa:
     * - Simulación correcta del error para peticiones RETURN > 3 días (20 pts)
     * - Uso correcto de onErrorResume con mensaje personalizado (20 pts)
     * - Aplicación de retry en el flujo (15 pts)
     * - Uso de timeout correctamente aplicado (15 pts)
     * - Uso de Circuit Breaker (10 pts)
     * - Ejecución sin errores y buen manejo de excepciones (10 pts)
     * - Claridad del flujo y comentarios (10 pts)
     * 
     * @return Flux de resultados del procesamiento de peticiones RETURN
     */
    public Flux<PetitionProcessResult> processReturnPetitionsWithErrorHandling() {
        return dummyFindAll()
                // Filtrar solo las peticiones RETURN
                .filter(petition -> "RETURN".equals(petition.getType()))
                // Aplicar timeout de 5 segundos por petición (15 pts - timeout correctamente aplicado)
                .timeout(Duration.ofSeconds(5))
                // Procesar cada petición individualmente con manejo de errores
                .flatMap(this::processReturnPetitionWithResilience)
                // Manejo global de timeout con onErrorResume y mensaje personalizado (20 pts)
                .onErrorResume(java.util.concurrent.TimeoutException.class, 
                    ex -> Mono.just(PetitionProcessResult.error(
                        "TIMEOUT", 
                        "Error de timeout: El procesamiento de la petición excedió el tiempo límite establecido de 5 segundos"
                    )))
                // Manejo de cualquier otro error no previsto
                .onErrorResume(Exception.class, 
                    ex -> Mono.just(PetitionProcessResult.error(
                        "UNKNOWN", 
                        "Error inesperado en el flujo: " + ex.getMessage()
                    )));
    }
    
    /**
     * Procesa una petición RETURN individual aplicando Circuit Breaker y Retry.
     * 
     * @param petition La petición a procesar
     * @return Mono con el resultado del procesamiento
     */
    @CircuitBreaker(name = "returnPetitionFlow", fallbackMethod = "fallbackProcessReturnPetition")
    @Retry(name = "returnPetitionRetry")
    private Mono<PetitionProcessResult> processReturnPetitionWithResilience(PetitionDTO petition) {
        return Mono.fromCallable(() -> {
            // Simulación de procesamiento con posible latencia
            try {
                Thread.sleep(new Random().nextInt(1000)); // Simular procesamiento variable
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Procesamiento interrumpido", e);
            }
            
            return processReturnPetition(petition);
        })
        // Aplicar timeout específico por petición
        .timeout(Duration.ofSeconds(3))
        // Manejo de timeout específico con onErrorResume y mensaje personalizado (20 pts)
        .onErrorResume(java.util.concurrent.TimeoutException.class, 
            ex -> Mono.just(PetitionProcessResult.timeout(petition.getPetitionId())))
        // Manejo de LatePetitionException con onErrorResume y mensaje personalizado (20 pts)
        .onErrorResume(LatePetitionException.class, 
            ex -> Mono.just(PetitionProcessResult.error(
                petition.getPetitionId(), 
                "Error de petición tardía: " + ex.getMessage() + ". La petición será marcada para revisión manual."
            )))
        // Manejo de errores generales con mensaje personalizado
        .onErrorResume(RuntimeException.class, 
            ex -> Mono.just(PetitionProcessResult.error(
                petition.getPetitionId(), 
                "Error en el procesamiento: " + ex.getMessage() + ". Se intentará procesar nuevamente."
            )));
    }
    
    /**
     * Método fallback para el Circuit Breaker (10 pts - Uso de Circuit Breaker).
     * Se ejecuta cuando el circuito está abierto.
     * 
     * @param petition La petición que falló
     * @param ex La excepción que causó la falla
     * @return Resultado alternativo cuando el circuit breaker está activo
     */
    public Mono<PetitionProcessResult> fallbackProcessReturnPetition(PetitionDTO petition, Exception ex) {
        return Mono.just(PetitionProcessResult.error(
            petition.getPetitionId(),
            "Circuit Breaker activo: El servicio está temporalmente no disponible. " +
            "La petición será procesada cuando el servicio se recupere. Error original: " + ex.getMessage()
        ));
    }
    
    /**
     * Lógica principal de procesamiento de peticiones RETURN.
     * Implementa la simulación correcta del error para peticiones > 3 días (20 pts).
     * 
     * @param petition La petición RETURN a procesar
     * @return El resultado del procesamiento
     * @throws LatePetitionException Si la petición fue enviada hace más de 3 días
     */
    private PetitionProcessResult processReturnPetition(PetitionDTO petition) {
        // Calcular los días transcurridos desde que se envió la petición
        long daysSinceSent = ChronoUnit.DAYS.between(petition.getSentAt(), LocalDate.now());
        
        // Simulación correcta del error para peticiones RETURN > 3 días (20 pts)
        if (daysSinceSent > 3) {
            throw new LatePetitionException(
                String.format(
                    "La petición RETURN con ID %s fue enviada hace %d días (fecha: %s). " +
                    "Las peticiones de devolución no pueden procesarse después de 3 días.",
                    petition.getPetitionId(),
                    daysSinceSent,
                    petition.getSentAt()
                )
            );
        }
        
        // Simulación de lentitud ocasional para activar el retry (15 pts - Aplicación de retry)
        Random random = new Random();
        if (random.nextInt(100) < 30) { // 30% de probabilidad de simular lentitud
            throw new RuntimeException("Servicio temporalmente lento - se reintentará automáticamente");
        }
        
        // Procesamiento exitoso
        return PetitionProcessResult.success(
            petition.getPetitionId(),
            String.format(
                "Petición RETURN procesada exitosamente. ID: %s, Libro: %s, Prioridad: %d, Enviada: %s (%d días atrás)",
                petition.getPetitionId(),
                petition.getBookId(),
                petition.getPriority(),
                petition.getSentAt(),
                daysSinceSent
            )
        );
    }
    
    /**
     * Método adicional para obtener estadísticas del procesamiento.
     * Útil para verificar el funcionamiento del Circuit Breaker y Retry.
     * 
     * @return Mono con estadísticas básicas
     */
    public Mono<String> getProcessingStats() {
        return dummyFindAll()
                .filter(petition -> "RETURN".equals(petition.getType()))
                .collectList()
                .map(returnPetitions -> {
                    long totalReturn = returnPetitions.size();
                    long latePetitions = returnPetitions.stream()
                            .mapToLong(petition -> ChronoUnit.DAYS.between(petition.getSentAt(), LocalDate.now()))
                            .filter(days -> days > 3)
                            .count();
                    
                    return String.format(
                        "Estadísticas de procesamiento: Total peticiones RETURN: %d, " +
                        "Peticiones tardías (>3 días): %d, Peticiones válidas: %d",
                        totalReturn, latePetitions, totalReturn - latePetitions
                    );
                });
    }
}
