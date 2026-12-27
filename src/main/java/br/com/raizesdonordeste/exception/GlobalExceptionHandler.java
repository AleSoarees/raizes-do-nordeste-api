package br.com.raizesdonordeste.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Converte qualquer falha da API no JSON de erro padrão. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroResponse> tratarCredenciaisInvalidas(CredenciaisInvalidasException ex,
                                                                   HttpServletRequest request) {
        return resposta(401, "CREDENCIAIS_INVALIDAS", ex.getMessage(), List.of(), request);
    }

    @ExceptionHandler(NaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(NaoEncontradoException ex, HttpServletRequest request) {
        return resposta(404, "NAO_ENCONTRADO", ex.getMessage(), ex.getDetalhes(), request);
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponse> tratarConflito(ConflitoException ex, HttpServletRequest request) {
        return resposta(409, ex.getError(), ex.getMessage(), ex.getDetalhes(), request);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<ErroResponse> tratarAcessoNegado(AcessoNegadoException ex, HttpServletRequest request) {
        return resposta(403, "ACESSO_NEGADO", ex.getMessage(), List.of(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponse> tratarAcessoNegadoSeguranca(AccessDeniedException ex, HttpServletRequest request) {
        return resposta(403, "ACESSO_NEGADO", "O perfil informado não pode executar esta operação.", List.of(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErroResponse> tratarNaoAutenticado(AuthenticationException ex, HttpServletRequest request) {
        return resposta(401, "NAO_AUTENTICADO", "Token ausente, inválido ou expirado.", List.of(), request);
    }

    @ExceptionHandler(ValidacaoException.class)
    public ResponseEntity<ErroResponse> tratarValidacaoDeRegra(ValidacaoException ex, HttpServletRequest request) {
        return resposta(422, "VALIDACAO", ex.getMessage(), ex.getDetalhes(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<DetalheErro> detalhes = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> new DetalheErro(erro.getField(), erro.getDefaultMessage()))
                .toList();
        return resposta(422, "VALIDACAO", "Um ou mais campos possuem valores inválidos.", detalhes, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponse> tratarParametroAusente(MissingServletRequestParameterException ex,
                                                               HttpServletRequest request) {
        List<DetalheErro> detalhes = List.of(new DetalheErro(ex.getParameterName(), "Parâmetro obrigatório ausente."));
        return resposta(422, "VALIDACAO", "Um ou mais campos possuem valores inválidos.", detalhes, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarTipoInvalido(MethodArgumentTypeMismatchException ex,
                                                           HttpServletRequest request) {
        List<DetalheErro> detalhes = List.of(new DetalheErro(ex.getName(), "Valor inválido."));
        return resposta(422, "VALIDACAO", "Um ou mais campos possuem valores inválidos.", detalhes, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonMalformado(HttpMessageNotReadableException ex,
                                                             HttpServletRequest request) {
        return resposta(400, "REQUISICAO_INVALIDA",
                "O corpo da requisição possui um JSON inválido ou malformado.", List.of(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> tratarRotaInexistente(NoResourceFoundException ex, HttpServletRequest request) {
        return resposta(404, "NAO_ENCONTRADO", "Recurso não encontrado.", List.of(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInesperado(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado em {}", request.getRequestURI(), ex);
        return resposta(500, "ERRO_INTERNO", "Erro interno do servidor.", List.of(), request);
    }

    private ResponseEntity<ErroResponse> resposta(int status, String erro, String mensagem,
                                                  List<DetalheErro> detalhes, HttpServletRequest request) {
        ErroResponse corpo = new ErroResponse(erro, mensagem, detalhes, Instant.now(), request.getRequestURI());
        return ResponseEntity.status(status).body(corpo);
    }
}
