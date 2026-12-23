package br.com.lanchonete.smashpoint.service.pedido;

import br.com.lanchonete.smashpoint.dto.responses.PedidoResponseDto;
import br.com.lanchonete.smashpoint.model.Status;
import br.com.lanchonete.smashpoint.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ListarPedidosInativos {

    private final PedidoRepository pedidoRepository;

    public List<PedidoResponseDto> listar(){
        LocalDateTime inicioDoDia = LocalDate.now().atStartOfDay();
        LocalDateTime fimDoDia = LocalDate.now().atTime(23,59,59);

        return pedidoRepository.findByStatusAndDataDesativacaoBetween(Status.DESATIVADO, inicioDoDia, fimDoDia).stream()
                .map(PedidoResponseDto::fromEntity)
                .toList();
    }
}
