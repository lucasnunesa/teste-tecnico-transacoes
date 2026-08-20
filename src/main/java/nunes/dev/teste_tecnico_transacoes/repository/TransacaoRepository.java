package nunes.dev.teste_tecnico_transacoes.repository;

import nunes.dev.teste_tecnico_transacoes.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByDataHoraAfter(OffsetDateTime dataHora);
}

