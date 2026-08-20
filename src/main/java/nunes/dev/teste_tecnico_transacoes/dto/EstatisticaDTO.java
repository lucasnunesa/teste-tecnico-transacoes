package nunes.dev.teste_tecnico_transacoes.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EstatisticaDTO {

    // JSON keys expected by the spec: soma, min, max, media, quantidade
    private BigDecimal soma;
    private BigDecimal media;
    private BigDecimal max;
    private BigDecimal min;
    private Long quantidade;
}
