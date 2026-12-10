package br.petersonaraujo.pvd_copiadora.config.exceptions;

import br.petersonaraujo.pvd_copiadora.config.exceptions.estoque.EstoqueInsuficienteException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.estoque.QuantidadeEstoqueInvalidaException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.produto.ProdutoInativoException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.produto.ProdutoNaoEncontradoException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.venda.VendaJaCanceladaException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.venda.VendaNaoEncontradaException;
import br.petersonaraujo.pvd_copiadora.config.exceptions.venda.VendaSemItensException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduz as exceções da aplicação para respostas HTTP padronizadas (ProblemDetail).
 * Estender ResponseEntityExceptionHandler já cobre os erros comuns do Spring MVC
 * (JSON malformado, enum inválido, método não permitido etc.) no mesmo formato.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler({ProdutoNaoEncontradoException.class, VendaNaoEncontradaException.class})
    public ProblemDetail handleNaoEncontrado(RuntimeException ex) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage());
    }

    @ExceptionHandler({EstoqueInsuficienteException.class, VendaJaCanceladaException.class})
    public ProblemDetail handleConflito(RuntimeException ex) {
        return problema(HttpStatus.CONFLICT, "Conflito com o estado atual", ex.getMessage());
    }

    @ExceptionHandler(ProdutoInativoException.class)
    public ProblemDetail handleRegraDeNegocio(RuntimeException ex) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio violada", ex.getMessage());
    }

    @ExceptionHandler(VendaSemItensException.class)
    public ProblemDetail handleEntradaInvalida(RuntimeException ex) {
        return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.getMessage());
    }

    // Rede de segurança: nunca devolve a mensagem interna ao cliente, só registra no log
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleErroInesperado(Exception ex) {
        log.error("Erro inesperado", ex);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno",
                "Ocorreu um erro inesperado. Tente novamente mais tarde.");
    }

    @ExceptionHandler(QuantidadeEstoqueInvalidaException.class)
    public ProblemDetail handleQuantidadeEstoqueInvalida(QuantidadeEstoqueInvalidaException ex) {
        return problemaDeValidacao(Map.of("quantidadeEstoque", ex.getMessage()));
    }

    // Formato único para qualquer erro de validação de campo
    private ProblemDetail problemaDeValidacao(Map<String, String> erros) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "Um ou mais campos são inválidos");
        problema.setProperty("erros", erros);
        return problema;
    }

    // Falhas de @Valid nos DTOs: devolve a lista de campos inválidos
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> erros = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro ->
                erros.merge(erro.getField(), String.valueOf(erro.getDefaultMessage()),
                        (anterior, nova) -> anterior + "; " + nova));

        return handleExceptionInternal(ex, problemaDeValidacao(erros), headers, status, request);
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        return problema;
    }
}
