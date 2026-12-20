package br.com.raizesdonordeste.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import tools.jackson.databind.exc.InvalidFormatException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.stream.Collectors;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(
            NaoEncontradoException ex,
            HttpServletRequest request) {

        ErroResponse resposta = new ErroResponse(
                "NAO_ENCONTRADO",
                ex.getMessage(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(resposta);
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponse> tratarConflito(
            ConflitoException ex,
            HttpServletRequest request) {

        ErroResponse resposta = new ErroResponse(
                ex.getError(),
                ex.getMessage(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(resposta);
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<ErroResponse> tratarAcessoNegado(
            AcessoNegadoException ex,
            HttpServletRequest request) {

        ErroResponse resposta = new ErroResponse(
                "ACESSO_NEGADO",
                ex.getMessage(),
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(resposta);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> tratarValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        List<DetalheErro> detalhes = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> new DetalheErro(
                        erro.getField(),
                        erro.getDefaultMessage()
                ))
                .collect(Collectors.toList());

        ErroResponse resposta = new ErroResponse(
                "VALIDACAO",
                "Um ou mais campos possuem valores invÃƒÆ’Ã‚Â¡lidos.",
                detalhes,
                Instant.now(),
                request.getRequestURI()
        );

        return ResponseEntity.status(422).body(resposta);
    }
        @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarJsonMalformado(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        ErroResponse resposta = new ErroResponse(
                "REQUISICAO_INVALIDA",
                "O corpo da requisição possui um JSON inválido ou malformado.",
                List.of(),
                Instant.now(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resposta);
    }
}