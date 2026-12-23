package br.com.lanchonete.smashpoint.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ---- 404: recurso não encontrado ----
    @ExceptionHandler({
            ClienteNaoEncontradoException.class,
            PedidoNaoEncontradoException.class,
            ProdutoNaoEncontradoException.class,
            ItemPedidoNaoEncontradoException.class
    })
    public ResponseEntity<ErrorResponse> handleNaoEncontrado(RuntimeException ex) {
        return erro(HttpStatus.NOT_FOUND, "Não encontrado", ex.getMessage());
    }

    // ---- 404: rota inexistente ----
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleRotaInexistente(NoResourceFoundException ex) {
        return erro(HttpStatus.NOT_FOUND, "Não encontrado", "Rota não encontrada: /" + ex.getResourcePath());
    }

    // ---- 409: conflito de estado (já existe / já está nesse status / regra de negócio bloqueando) ----
    @ExceptionHandler({
            ClienteExistenteNoBancoException.class,
            ProdutoExistenteNoBancoException.class,
            ClienteComPedidoAtivoJaExistenteException.class,
            PedidoJaAtivoException.class,
            PedidoJaDesativadoException.class,
            ProdutoJaAtivadoException.class,
            ProdutoJaDesativadoException.class,
            PedidoInativoException.class,
            ProdutoInativoException.class,
            PrazoReativacaoExpiradoException.class
    })
    public ResponseEntity<ErrorResponse> handleConflito(RuntimeException ex) {
        return erro(HttpStatus.CONFLICT, "Conflito", ex.getMessage());
    }

    // ---- 409: violação de restrição do banco (ex.: CPF/nome duplicado em requisições simultâneas) ----
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleIntegridade(DataIntegrityViolationException ex) {
        log.warn("Violação de integridade no banco: {}", ex.getMostSpecificCause().getMessage());
        return erro(HttpStatus.CONFLICT, "Conflito", "O registro viola uma restrição do banco (ex.: valor duplicado).");
    }

    // ---- 400: entrada inválida ----
    @ExceptionHandler(CategoriaInvalidaException.class)
    public ResponseEntity<ErrorResponse> handleEntradaInvalida(CategoriaInvalidaException ex) {
        return erro(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.getMessage());
    }

    // ---- 400: JSON malformado ou com tipo errado (ex.: "quantidade": "abc") ----
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleCorpoInvalido(HttpMessageNotReadableException ex) {
        return erro(HttpStatus.BAD_REQUEST, "Requisição inválida", "Corpo da requisição ausente ou malformado.");
    }

    // ---- 400: parâmetro de rota com tipo errado (ex.: /itens/pedido/abc) ----
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTipoParametro(MethodArgumentTypeMismatchException ex) {
        return erro(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Valor inválido para o parâmetro '" + ex.getName() + "': " + ex.getValue());
    }

    // ---- 400: parâmetro obrigatório ausente (ex.: GET /produtos sem ?nome=) ----
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleParametroAusente(MissingServletRequestParameterException ex) {
        return erro(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Parâmetro obrigatório ausente: '" + ex.getParameterName() + "'");
    }

    // ---- 400: falha de @Valid nos DTOs (campos obrigatórios, @CPF, @Min/@Max, etc.) ----
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro ->
                erros.put(erro.getField(), erro.getDefaultMessage())
        );

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 400);
        body.put("error", "Erro de validação");
        body.put("campos", erros);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ---- 405: método HTTP não suportado na rota ----
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMetodoNaoSuportado(HttpRequestMethodNotSupportedException ex) {
        return erro(HttpStatus.METHOD_NOT_ALLOWED, "Método não permitido",
                "Método " + ex.getMethod() + " não é suportado nesta rota.");
    }

    // ---- 415: Content-Type não suportado (ex.: enviar sem application/json) ----
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return erro(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de mídia não suportado",
                "Use Content-Type: application/json.");
    }

    // ---- 500: qualquer coisa não mapeada (rede de segurança, não deveria ser o caminho normal) ----
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenerico(Exception ex) {
        log.error("Erro inesperado", ex);
        return erro(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "Ocorreu um erro inesperado.");
    }

    private ResponseEntity<ErrorResponse> erro(HttpStatus status, String error, String message) {
        return ResponseEntity.status(status).body(ErrorResponse.of(status.value(), error, message));
    }
}
