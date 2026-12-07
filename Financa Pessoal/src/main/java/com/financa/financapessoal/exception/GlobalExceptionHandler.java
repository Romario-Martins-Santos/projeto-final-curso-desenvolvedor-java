package com.financa.financapessoal.exception;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Componente centralizado responsável por capturar exceções lançadas pelos
 * controladores e serviços, convertendo-as em respostas HTTP estruturadas.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Trata casos em que um registro não existe no banco de dados ou não pertence
     * ao usuário autenticado (HTTP 404 Not Found).
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErroResposta> tratarEntidadeNaoEncontrada(
            EntityNotFoundException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.NOT_FOUND;
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
        return ResponseEntity.status(status).body(corpo);
    }

    /**
     * Trata violações de regras de negócio lançadas pelos serviços, como nomes duplicados,
     * categoria incompatível com o tipo de transação ou parcelamento inválido (HTTP 400 Bad Request).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResposta> tratarRegraDeNegocio(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
        return ResponseEntity.status(status).body(corpo);
    }

    /**
     * Trata falhas das anotações de validação (@NotBlank, @NotNull, @Positive, etc.)
     * nos RequestDTOs recebidos pelos controladores (HTTP 400 Bad Request).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacaoCampos(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        List<ErroResposta.ErroCampo> camposInvalidos = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(erro -> new ErroResposta.ErroCampo(erro.getField(), erro.getDefaultMessage()))
                .toList();

        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "Erro de validação nos dados enviados.",
                request.getRequestURI(),
                camposInvalidos
        );
        return ResponseEntity.status(status).body(corpo);
    }

    /**
     * Trata pedidos com JSON malformado, datas inválidas ou valores inexistentes
     * para enums como Tipo ou Perfil (HTTP 400 Bad Request).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> tratarCorpoIlegivel(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.BAD_REQUEST;
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "Formato de requisição inválido. Verifique a sintaxe do JSON, datas e valores permitidos.",
                request.getRequestURI(),
                List.of()
        );
        return ResponseEntity.status(status).body(corpo);
    }

    /**
     * Trata requisições feitas para rotas ou endpoints inexistentes na API (HTTP 404 Not Found).
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResposta> tratarRotaNaoEncontrada(
            NoResourceFoundException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.NOT_FOUND;
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "O recurso ou endpoint solicitado não foi encontrado.",
                request.getRequestURI(),
                List.of()
        );
        return ResponseEntity.status(status).body(corpo);
    }

    /**
     * Rede de segurança para exceções inesperadas, evitando a exposição de detalhes
     * internos do servidor ao cliente (HTTP 500 Internal Server Error).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResposta> tratarErroInesperado(
            Exception ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "Ocorreu um erro interno inesperado no servidor.",
                request.getRequestURI(),
                List.of()
        );
        return ResponseEntity.status(status).body(corpo);
    }

    /**
     * Trata tentativas de acesso a endpoints restritos a outro perfil (HTTP 403 Forbidden).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResposta> tratarAcessoNegado(
            AccessDeniedException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.FORBIDDEN;
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "Você não tem permissão para executar esta operação.",
                request.getRequestURI(),
                List.of()
        );
        return ResponseEntity.status(status).body(corpo);
    }

    /**
     * Trata conflitos de integridade referencial no banco, como tentar excluir
     * uma categoria, meio de pagamento ou tag vinculada a transações (HTTP 409 Conflict).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResposta> tratarIntegridadeDados(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        HttpStatus status = HttpStatus.CONFLICT;
        ErroResposta corpo = new ErroResposta(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "Não é possível concluir a operação pois existem registros vinculados.",
                request.getRequestURI(),
                List.of()
        );
        return ResponseEntity.status(status).body(corpo);
    }

}