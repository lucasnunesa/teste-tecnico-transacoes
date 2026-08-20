package nunes.dev.teste_tecnico_transacoes.exception;

import org.springframework.http.HttpStatus;

public class TransacaoException extends RuntimeException {

    private final HttpStatus status;

    public TransacaoException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public TransacaoException(String message, HttpStatus status) {
        super(message);
        this.status = status == null ? HttpStatus.BAD_REQUEST : status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
