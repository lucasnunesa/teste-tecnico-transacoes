package nunes.dev.teste_tecnico_transacoes.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class TransacaoRequestDTO {
    private BigDecimal valor;
    private OffsetDateTime dataHora;
}
