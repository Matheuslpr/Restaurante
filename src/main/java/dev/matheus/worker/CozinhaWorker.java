package dev.matheus.worker;

import dev.matheus.model.PedidoItem;
import dev.matheus.model.enums.StatusItemPedido;
import dev.matheus.repository.PedidoItemRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class CozinhaWorker {

    private final PedidoItemRepository repository;

    private final ExecutorService executorService =
            Executors.newVirtualThreadPerTaskExecutor();

    public CozinhaWorker(PedidoItemRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedRate = 6000)
    public void verificarItensATrasados(){
        List<PedidoItem> itensEmPreparo =
                repository.buscarItensComProdutoEpedido(StatusItemPedido.EM_PREPARO);
        for (PedidoItem item : itensEmPreparo){
            executorService.submit(()-> verificarItem(item));
        }
    }

    public void verificarItem(PedidoItem item){
        if (item.getDataInicioPreparo() == null){
            return;
        }

        Integer tempoPreparo = item.getProduto().getTempoPreparoMinutos();

        if (tempoPreparo == null || tempoPreparo <= 0) {
            return;
        }

        long minutosEmPreparo = Duration.between(
                item.getDataInicioPreparo(),
                LocalDateTime.now()
        ).toMinutes();

        if (minutosEmPreparo > tempoPreparo) {
            System.out.println("""
                    [ALERTA COZINHA]
                    Item atrasado:
                    Pedido: %d
                    Mesa: %d
                    Produto: %s
                    Tempo esperado: %d minutos
                    Tempo em preparo: %d minutos
                    """.formatted(
                    item.getPedido().getId(),
                    item.getPedido().getMesa().getNumero(),
                    item.getProduto().getNome(),
                    tempoPreparo,
                    minutosEmPreparo
            ));
        }
    }
}