package nunes.dev.teste_tecnico_transacoes.controller;

import nunes.dev.teste_tecnico_transacoes.dto.EstatisticaDTO;
import nunes.dev.teste_tecnico_transacoes.service.TransacaoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/estatistica")
public class EstatisticaController {

    private static final Logger log = LoggerFactory.getLogger(EstatisticaController.class);

    @Autowired private TransacaoService transacaoService;

    @GetMapping
    public ResponseEntity<EstatisticaDTO> obterEstatistica(){
        EstatisticaDTO estatistica = transacaoService.obterEstatistica();
        log.info("Estatísticas respondidas: count={}, sum={}, avg={}, min={}, max={}",
                estatistica.getQuantidade(),
                estatistica.getSoma(),
                estatistica.getMedia(),
                estatistica.getMin(),
                estatistica.getMax());
        return ResponseEntity.ok(estatistica);
    }
}