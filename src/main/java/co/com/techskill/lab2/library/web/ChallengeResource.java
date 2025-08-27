package co.com.techskill.lab2.library.web;

import co.com.techskill.lab2.library.domain.dto.PetitionProcessResult;
import co.com.techskill.lab2.library.service.dummy.PetitionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Controlador REST para los endpoints del desafío.
 * Expone las funcionalidades implementadas para el procesamiento de peticiones RETURN.
 */
@RestController
@RequestMapping("/api/challenge")
public class ChallengeResource {

    private final PetitionService petitionService;

    public ChallengeResource(PetitionService petitionService) {
        this.petitionService = petitionService;
    }

    /**
     * Endpoint principal del desafío que procesa todas las peticiones RETURN
     * con manejo completo de errores, retry, timeout y circuit breaker.
     * 
     * @return Flux con los resultados del procesamiento
     */
    @GetMapping(value = "/process-returns", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<PetitionProcessResult> processReturnPetitions() {
        return petitionService.processReturnPetitionsWithErrorHandling()
                .doOnNext(result -> 
                    System.out.println("Resultado procesado: " + result.getPetitionId() + 
                                     " - Status: " + result.getStatus() + 
                                     " - Message: " + result.getMessage()))
                .doOnError(error -> 
                    System.err.println("Error en el flujo principal: " + error.getMessage()))
                .doOnComplete(() -> 
                    System.out.println("Procesamiento completado para todas las peticiones RETURN"));
    }

    /**
     * Endpoint para obtener estadísticas del procesamiento.
     * 
     * @return Mono con estadísticas básicas
     */
    @GetMapping("/stats")
    public Mono<String> getProcessingStats() {
        return petitionService.getProcessingStats();
    }
    
    /**
     * Endpoint de prueba para verificar que el servicio está funcionando.
     * 
     * @return Mensaje de confirmación
     */
    @GetMapping("/health")
    public Mono<String> health() {
        return Mono.just("Desafío #2 - Servicio funcionando correctamente. " +
                        "Endpoints disponibles: /process-returns, /stats");
    }
}
