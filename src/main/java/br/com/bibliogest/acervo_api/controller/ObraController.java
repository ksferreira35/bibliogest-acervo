package br.com.bibliogest.acervo_api.controller;

import br.com.bibliogest.acervo_api.dto.ObraRequest;
import br.com.bibliogest.acervo_api.dto.ObraResponse;
import br.com.bibliogest.acervo_api.dto.PaginaResponse;
import br.com.bibliogest.acervo_api.service.ObraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/obras")
@Tag(name = "Obras", description = "Endpoints para gerenciamento de obras")
public class ObraController {
    private final ObraService service;

    public ObraController(ObraService service) {
        this.service = service;
    }

    @Operation(
        summary = "Cadastrar obra",
        description = "Requer JWT com a função BIBLIOTECARIO. Use os IDs de uma categoria e dos autores já cadastrados. Os IDs do exemplo são ilustrativos.",
        security = @SecurityRequirement(name = "bearerAuth"),
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObraRequest.class),
                examples = @ExampleObject(value = "{\"titulo\": \"Obra de exemplo\", \"categoriaId\": \"00000000-0000-4000-8000-000000000001\", \"autorIds\": [\"00000000-0000-4000-8000-000000000002\"], \"volume\": \"1\", \"isbn\": \"9788535921600\", \"descricao\": \"Sinopse de exemplo.\"}"))))
    @ApiResponse(responseCode = "201", description = "Recurso criado.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Dados inválidos, categoria inexistente ou autor inexistente.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Conflito com o estado atual do recurso.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('BIBLIOTECARIO')")
    public ObraResponse cadastrar(@Valid @RequestBody ObraRequest request) {
        return service.cadastrar(request);
    }


    @Operation(
        summary = "Listar obras",
        description = "Requer JWT com a função LEITOR ou BIBLIOTECARIO. Busca paginada por título, autor, categoria ou ISBN. A primeira página é 0 e o tamanho máximo é 100.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Operação concluída.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos ou corpo da requisição malformado.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public PaginaResponse<ObraResponse> listar(
            @RequestParam(defaultValue = "0") @Min(0) @Max(1000000) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanho,
            @RequestParam(required = false) @Size(max = 100) String busca,
            @RequestParam(required = false) UUID categoriaId
    ) {
        return service.listar(pagina, tamanho, busca, categoriaId);
    }

    @Operation(
        summary = "Consultar obras em lote",
        description = "Requer JWT com a função LEITOR ou BIBLIOTECARIO. Informe de 1 a 100 IDs no parâmetro ids.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Operação concluída.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos ou corpo da requisição malformado.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/resumo")
    public List<ObraResponse> resumir(@RequestParam @Size(min = 1, max = 100) Set<UUID> ids) {
        return service.resumir(ids);
    }

    @Operation(
        summary = "Atualizar obra",
        description = "Requer JWT com a função BIBLIOTECARIO. Substitui os campos editáveis e preserva o ID da obra.",
        security = @SecurityRequirement(name = "bearerAuth"),
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObraRequest.class),
                examples = @ExampleObject(value = "{\"titulo\": \"Obra de exemplo\", \"categoriaId\": \"00000000-0000-4000-8000-000000000001\", \"autorIds\": [\"00000000-0000-4000-8000-000000000002\"], \"volume\": \"1\", \"isbn\": \"9788535921600\", \"descricao\": \"Sinopse de exemplo.\"}"))))
    @ApiResponse(responseCode = "200", description = "Operação concluída.",
        useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Dados inválidos, categoria inexistente ou autor inexistente.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Obra não encontrada.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Conflito com o estado atual do recurso.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('BIBLIOTECARIO')")
    public ObraResponse atualizar(@PathVariable UUID id, @Valid @RequestBody ObraRequest request) {
        return service.atualizar(id, request);
    }

    @Operation(
        summary = "Excluir obra",
        description = "Requer JWT com a função BIBLIOTECARIO.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Operação concluída, sem corpo de resposta.",
        content = @Content)
    @ApiResponse(responseCode = "401", description = "JWT ausente, inválido ou expirado.", content = @Content)
    @ApiResponse(responseCode = "403", description = "Função insuficiente para a operação.", content = @Content)
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos ou corpo da requisição malformado.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Obra não encontrada.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "A obra tem exemplares vinculados ou conflita com uma restrição do acervo.",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('BIBLIOTECARIO')")
    public void excluir(@PathVariable UUID id) {
        service.excluir(id);
    }

    @Operation(
        summary = "Consultar obra por ID",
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
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ObraResponse buscarPorUUID(@PathVariable UUID id) {
        return service.buscarPorUUID(id);
    }
}
