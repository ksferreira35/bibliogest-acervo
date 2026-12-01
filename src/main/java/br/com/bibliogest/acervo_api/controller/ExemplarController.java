package br.com.bibliogest.acervo_api.controller;

import br.com.bibliogest.acervo_api.dto.ExemplarRequest;
import br.com.bibliogest.acervo_api.dto.ExemplarResponse;
import br.com.bibliogest.acervo_api.service.ExemplarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/obras/{obraId}/exemplares")
@Tag(name = "Exemplares", description = "Endpoints para gerenciamento de exemplares")
public class ExemplarController {
    private final ExemplarService service;

    public ExemplarController(ExemplarService service) {
        this.service = service;
    }

    @Operation(
        summary = "Cadastrar exemplar",
        description = "Requer JWT com a função BIBLIOTECARIO.",
        security = @SecurityRequirement(name = "bearerAuth"),
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ExemplarRequest.class),
                examples = @ExampleObject(value = "{\"codigoTombo\": \"LIT-001\"}"))))
    @ApiResponse(responseCode = "201", description = "Recurso criado.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos ou corpo da requisição malformado.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Obra não encontrada.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Código de tombo já cadastrado.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('BIBLIOTECARIO')")
    public ExemplarResponse cadastrar(
            @PathVariable("obraId") UUID obraId,
            @Valid @RequestBody ExemplarRequest request
    ) {
        return service.cadastrar(obraId, request);
    }

    @Operation(
        summary = "Listar exemplares de uma obra",
        description = "Requer JWT com a função LEITOR ou BIBLIOTECARIO.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Operação concluída.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos ou corpo da requisição malformado.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Obra não encontrada.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ExemplarResponse> listar(@PathVariable("obraId") UUID obraId) {
        return service.listar(obraId);
    }
}
