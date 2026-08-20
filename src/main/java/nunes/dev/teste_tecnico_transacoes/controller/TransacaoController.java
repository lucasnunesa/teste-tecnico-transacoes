package nunes.dev.teste_tecnico_transacoes.controller;

import nunes.dev.teste_tecnico_transacoes.dto.TransacaoRequestDTO;
import nunes.dev.teste_tecnico_transacoes.exception.TransacaoException;
import nunes.dev.teste_tecnico_transacoes.service.TransacaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transacao")
public class TransacaoController {

    private static final Logger log = LoggerFactory.getLogger(TransacaoController.class);

    @Autowired private TransacaoService transacaoService;

    @PostMapping
    public ResponseEntity<String> transferir(@RequestBody TransacaoRequestDTO transacaoRequestDTO){
        try {
            transacaoService.tranferir(transacaoRequestDTO.getValor(),
                    transacaoRequestDTO.getDataHora());
            log.info("Transação aceita e registrada: valor={}, dataHora={}",
                    transacaoRequestDTO != null ? transacaoRequestDTO.getValor() : null,
                    transacaoRequestDTO != null ? transacaoRequestDTO.getDataHora() : null);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (TransacaoException e) {
            log.warn("Transação rejeitada: valor={}, dataHora={}, status={}, motivo={}",
                    transacaoRequestDTO != null ? transacaoRequestDTO.getValor() : null,
                    transacaoRequestDTO != null ? transacaoRequestDTO.getDataHora() : null,
                    e.getStatus(),
                    e.getMessage());
            return ResponseEntity.status(e.getStatus()).body(e.getMessage());
        } catch (Exception e) {
            log.error("Erro inesperado ao processar transação: valor={}, dataHora={}",
                    transacaoRequestDTO != null ? transacaoRequestDTO.getValor() : null,
                    transacaoRequestDTO != null ? transacaoRequestDTO.getDataHora() : null,
                    e);
            throw e;
        }
    }

    @DeleteMapping
    public ResponseEntity<Void> deletarTodas(){
        log.info("Solicitada limpeza de todas as transações");
        transacaoService.deletarTodasTransacoes();
        log.info("Limpeza concluída com sucesso");
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleHttpMessageNotReadable(HttpMessageNotReadableException exception) {
        log.warn("JSON inválido recebido na requisição de transação: {}", exception.getMostSpecificCause(), exception);
        return ResponseEntity.badRequest().build();
    }
}