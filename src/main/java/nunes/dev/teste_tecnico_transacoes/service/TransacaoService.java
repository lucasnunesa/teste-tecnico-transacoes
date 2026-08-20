package nunes.dev.teste_tecnico_transacoes.service;

import nunes.dev.teste_tecnico_transacoes.dto.EstatisticaDTO;
import nunes.dev.teste_tecnico_transacoes.exception.TransacaoException;
import nunes.dev.teste_tecnico_transacoes.model.Transacao;
import nunes.dev.teste_tecnico_transacoes.repository.TransacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class TransacaoService {

    private static final Logger log = LoggerFactory.getLogger(TransacaoService.class);

    @Autowired private TransacaoRepository transacaoRepository;

    public void tranferir(BigDecimal valor,
                          OffsetDateTime dataHora){
        validarTransacao(valor);
        validarDataHora(dataHora);

        Transacao transacao = new Transacao();
        transacao.setValor(valor);
        transacao.setDataHora(dataHora);

        Transacao transacaoSalva = transacaoRepository.save(transacao);
        log.info("Transação persistida: id={}, valor={}, dataHora={}",
                transacaoSalva.getId(), transacaoSalva.getValor(), transacaoSalva.getDataHora());
    }

    public void deletarTodasTransacoes() {
        transacaoRepository.deleteAll();
        log.info("Limpeza de transações concluída");
    }

    public EstatisticaDTO obterEstatistica() {
        OffsetDateTime limite = OffsetDateTime.now().minusSeconds(60);
        List<Transacao> lista = transacaoRepository.findByDataHoraAfter(limite);
        log.debug("Consulta de estatística: limite={}, transacoesEncontradas={}", limite, lista == null ? 0 : lista.size());

        EstatisticaDTO dto = new EstatisticaDTO();

        if (lista == null || lista.isEmpty()) {
            dto.setSoma(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            dto.setMedia(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            dto.setMax(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            dto.setMin(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
            dto.setQuantidade(0L);
            log.debug("Nenhuma transação encontrada na janela de 60 segundos");
            return dto;
        }

        BigDecimal soma = lista.stream()
                .map(Transacao::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long quantidade = lista.size();
        BigDecimal media = soma.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.HALF_UP);

        BigDecimal max = lista.stream().map(Transacao::getValor).max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);
        BigDecimal min = lista.stream().map(Transacao::getValor).min(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);

        dto.setSoma(soma.setScale(2, RoundingMode.HALF_UP));
        dto.setMedia(media.setScale(2, RoundingMode.HALF_UP));
        dto.setMax(max.setScale(2, RoundingMode.HALF_UP));
        dto.setMin(min.setScale(2, RoundingMode.HALF_UP));
        dto.setQuantidade(quantidade);

        log.info("Estatísticas calculadas: count={}, sum={}, avg={}, min={}, max={}",
                quantidade, dto.getSoma(), dto.getMedia(), dto.getMin(), dto.getMax());

        return dto;
    }

    private void validarTransacao(BigDecimal valor) {

        if (valor == null) {
            log.warn("Validação falhou: valor nulo");
            throw new TransacaoException("Valor da transação não pode ser nulo.",
                    HttpStatus.BAD_REQUEST);
        }

        if (BigDecimal.ZERO.equals(valor) || valor.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Validação falhou: valor fora do intervalo permitido; valor={}", valor);
            throw new TransacaoException("Valor da transação deve ser maior que zero.",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }


    }

    private void validarDataHora (OffsetDateTime dataHora) {

        if (dataHora == null) {
            log.warn("Validação falhou: dataHora nula");
            throw new TransacaoException("Data e hora da transação não podem ser nulas.",
                    HttpStatus.BAD_REQUEST);
        }

        if (dataHora.isAfter(OffsetDateTime.now())) {
            log.warn("Validação falhou: dataHora futura recebida; dataHora={}", dataHora);
            throw new TransacaoException("Data e hora da transação não podem ser futuras.",
                    HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }
}