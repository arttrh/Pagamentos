package br.com.senai.pagamento.exception;

import br.com.senai.pagamento.exception.type.GatewayNotSupportedException;
import br.com.senai.pagamento.exception.type.InvalidPaymentStateException;
import br.com.senai.pagamento.exception.type.InvalidWebhookSignatureException;
import br.com.senai.pagamento.exception.type.PaymentNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converte as excecoes da aplicacao em respostas HTTP com significado.
 * Sem isto, tudo virava 500 com stack trace no corpo.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Pagamento inexistente -> 404. */
    @ExceptionHandler(PaymentNotFoundException.class)
    public ProblemDetail pagamentoNaoEncontrado(PaymentNotFoundException e) {
        return problema(HttpStatus.NOT_FOUND, "Pagamento nao encontrado", e.getMessage());
    }

    /** Transicao de status invalida (ex.: estornar PENDING) -> 409. */
    @ExceptionHandler(InvalidPaymentStateException.class)
    public ProblemDetail estadoInvalido(InvalidPaymentStateException e) {
        return problema(HttpStatus.CONFLICT, "Operacao nao permitida neste status", e.getMessage());
    }

    /** Assinatura de webhook ausente/errada -> 401. */
    @ExceptionHandler(InvalidWebhookSignatureException.class)
    public ProblemDetail assinaturaInvalida(InvalidWebhookSignatureException e) {
        log.warn("Webhook recusado: {}", e.getMessage());
        return problema(HttpStatus.UNAUTHORIZED, "Webhook nao autenticado", e.getMessage());
    }

    /** Gateway pedido sem implementacao -> 422. */
    @ExceptionHandler(GatewayNotSupportedException.class)
    public ProblemDetail gatewayNaoSuportado(GatewayNotSupportedException e) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Gateway nao suportado", e.getMessage());
    }

    /** businessReference/externalPaymentId duplicado -> 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail violacaoDeIntegridade(DataIntegrityViolationException e) {
        log.warn("Violacao de integridade: {}", e.getMessage());
        return problema(
                HttpStatus.CONFLICT,
                "Registro duplicado",
                "Ja existe um pagamento com esta referencia."
        );
    }

    /** Corpo invalido segundo o Bean Validation -> 400, com o detalhe por campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail corpoInvalido(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(erro ->
                campos.putIfAbsent(erro.getField(), erro.getDefaultMessage())
        );

        ProblemDetail problema = problema(
                HttpStatus.BAD_REQUEST,
                "Requisicao invalida",
                "Confira os campos informados."
        );
        problema.setProperty("campos", campos);
        return problema;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail argumentoInvalido(IllegalArgumentException e) {
        return problema(HttpStatus.BAD_REQUEST, "Requisicao invalida", e.getMessage());
    }

    /** Rede de seguranca: qualquer coisa nao prevista vira 500 sem vazar stack trace. */
    @ExceptionHandler(Exception.class)
    public ProblemDetail erroInesperado(Exception e) {
        log.error("Erro nao tratado", e);
        return problema(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno",
                "Nao foi possivel processar a requisicao."
        );
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatus(status);
        problema.setTitle(titulo);
        problema.setDetail(detalhe);
        return problema;
    }
}
