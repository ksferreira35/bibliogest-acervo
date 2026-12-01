package br.com.bibliogest.acervo_api.controller;

import br.com.bibliogest.acervo_api.dto.ObraResponse;
import br.com.bibliogest.acervo_api.service.CapaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@Tag(name = "Capas", description = "Envio e consulta de capas das obras")
public class CapaController {
    private final CapaService service;

    public CapaController(CapaService service) {
        this.service = service;
    }

    @Operation(
        summary = "Enviar ou substituir capa",
        description = "Requer JWT com a função BIBLIOTECARIO. Envie uma imagem JPEG ou PNG na parte arquivo do formulário multipart. Dimensão máxima de 2048 × 2048 pixels.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Operação concluída.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Imagem ausente ou dimensões inválidas.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Obra não encontrada.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "413", description = "Arquivo excede o limite de tamanho.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "415", description = "Formato de imagem não aceito.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "500", description = "Falha ao salvar a capa.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping(path = "/api/v1/obras/{obraId}/capa", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('BIBLIOTECARIO')")
    public ObraResponse enviar(@PathVariable UUID obraId, @RequestPart("arquivo") MultipartFile arquivo) {
        return service.salvar(obraId, arquivo);
    }

    @Operation(
        summary = "Consultar capa em JPEG",
        description = "Consulta pública da imagem de capa.")
    @ApiResponse(responseCode = "200", description = "Operação concluída.",
        content = @Content(mediaType = "image/jpeg", schema = @Schema(type = "string", format = "binary")))
    @ApiResponse(responseCode = "400", description = "Identificador da obra inválido.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Capa não encontrada.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "500", description = "Falha ao ler a capa.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/capas/{obraId}.jpg")
    public ResponseEntity<byte[]> buscar(@PathVariable UUID obraId) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.noStore())
                .body(service.buscar(obraId));
    }
}
