package co.com.techskill.lab2.library.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO que representa el resultado del procesamiento de una petición RETURN.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PetitionProcessResult {
    private String petitionId;
    private String status;
    private String message;
    private Boolean processed;
    
    public static PetitionProcessResult success(String petitionId, String message) {
        return new PetitionProcessResult(petitionId, "SUCCESS", message, true);
    }
    
    public static PetitionProcessResult error(String petitionId, String message) {
        return new PetitionProcessResult(petitionId, "ERROR", message, false);
    }
    
    public static PetitionProcessResult timeout(String petitionId) {
        return new PetitionProcessResult(petitionId, "TIMEOUT", "Procesamiento suspendido por timeout", false);
    }
}
