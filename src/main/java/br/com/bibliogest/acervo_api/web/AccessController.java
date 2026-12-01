package br.com.bibliogest.acervo_api.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.Map;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Accesses", description = "Endpoints sem efeitos colaterais para verificar a integração de autenticação.")
public class AccessController {
    @Operation(
        summary = "Verificar acesso autenticado",
        description = "Requer JWT com a função LEITOR ou BIBLIOTECARIO.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Operação concluída.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @GetMapping("/api/status")
    Map<String, String> status(Authentication authentication) {
        return Map.of("application", "acervo-api", "subject", authentication.getName());
    }

    @Operation(
        summary = "Verificar acesso de bibliotecário",
        description = "Requer JWT com a função BIBLIOTECARIO.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Operação concluída.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @GetMapping("/api/admin/status")
    @PreAuthorize("hasRole('BIBLIOTECARIO')")
    public Map<String, String> adminStatus() {
        return Map.of("application", "acervo-api", "access", "BIBLIOTECARIO");
    }
}
