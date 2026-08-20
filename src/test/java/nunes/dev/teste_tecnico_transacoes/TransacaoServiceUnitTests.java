package nunes.dev.teste_tecnico_transacoes;

import nunes.dev.teste_tecnico_transacoes.exception.TransacaoException;
import nunes.dev.teste_tecnico_transacoes.model.Transacao;
import nunes.dev.teste_tecnico_transacoes.repository.TransacaoRepository;
import nunes.dev.teste_tecnico_transacoes.service.TransacaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TransacaoServiceUnitTests {

    private TransacaoService service;
    private List<Transacao> store;

    @BeforeEach
    public void setup() throws Exception {
        service = new TransacaoService();
        store = new ArrayList<>();

        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String name = method.getName();
                if ("save".equals(name)) {
                    Transacao t = (Transacao) args[0];
                    // simulate id assignment
                    t.setId((long) (store.size() + 1));
                    store.add(t);
                    return t;
                }
                if ("deleteAll".equals(name)) {
                    store.clear();
                    return null;
                }
                if ("findByDataHoraAfter".equals(name)) {
                    OffsetDateTime limite = (OffsetDateTime) args[0];
                    List<Transacao> out = new ArrayList<>();
                    for (Transacao t : store) {
                        if (t.getDataHora().isAfter(limite)) {
                            out.add(t);
                        }
                    }
                    return out;
                }
                // default return for other methods
                return null;
            }
        };

        TransacaoRepository repoProxy = (TransacaoRepository) Proxy.newProxyInstance(
                TransacaoRepository.class.getClassLoader(),
                new Class[]{TransacaoRepository.class},
                handler
        );

        Field f = TransacaoService.class.getDeclaredField("transacaoRepository");
        f.setAccessible(true);
        f.set(service, repoProxy);
    }

    @Test
    public void transferir_valida_deve_salvar_transacao() {
        OffsetDateTime now = OffsetDateTime.now();
        service.tranferir(new BigDecimal("10.50"), now);

        // stats should count it
        var stats = service.obterEstatistica();
        assertEquals(1L, stats.getQuantidade().longValue());
        assertEquals(new BigDecimal("10.50"), stats.getSoma());
    }

    @Test
    public void transferir_valor_nulo_deve_lancar_bad_request() {
        OffsetDateTime now = OffsetDateTime.now();
        TransacaoException ex = assertThrows(TransacaoException.class, () -> {
            service.tranferir(null, now);
        });
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    public void transferir_valor_zero_ou_negativo_deve_lancar_unprocessable() {
        OffsetDateTime now = OffsetDateTime.now();
        TransacaoException exZero = assertThrows(TransacaoException.class, () -> {
            service.tranferir(BigDecimal.ZERO, now);
        });
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, exZero.getStatus());

        TransacaoException exNeg = assertThrows(TransacaoException.class, () -> {
            service.tranferir(new BigDecimal("-1.00"), now);
        });
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, exNeg.getStatus());
    }

    @Test
    public void transferir_data_futura_deve_lancar_unprocessable() {
        OffsetDateTime future = OffsetDateTime.now().plusMinutes(5);
        TransacaoException ex = assertThrows(TransacaoException.class, () -> {
            service.tranferir(new BigDecimal("5.00"), future);
        });
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ex.getStatus());
    }

    @Test
    public void deletar_todas_transacoes_deve_limpar_e_stats_zero() {
        OffsetDateTime now = OffsetDateTime.now();
        service.tranferir(new BigDecimal("20.00"), now);
        assertEquals(1L, service.obterEstatistica().getQuantidade().longValue());

        service.deletarTodasTransacoes();
        var stats = service.obterEstatistica();
        assertEquals(0L, stats.getQuantidade().longValue());
        assertEquals(new BigDecimal("0.00"), stats.getSoma());
        assertEquals(new BigDecimal("0.00"), stats.getMedia());
    }

    @Test
    public void obter_estatistica_sem_transacoes_retorna_zeros() {
        var stats = service.obterEstatistica();
        assertEquals(0L, stats.getQuantidade().longValue());
        assertEquals(new BigDecimal("0.00"), stats.getSoma());
        assertEquals(new BigDecimal("0.00"), stats.getMedia());
    }
}