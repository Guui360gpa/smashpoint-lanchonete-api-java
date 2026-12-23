package br.com.lanchonete.smashpoint.service.pedido;

import br.com.lanchonete.smashpoint.dto.responses.PedidoResponseDto;
import br.com.lanchonete.smashpoint.model.Status;
import br.com.lanchonete.smashpoint.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ListarPedidosInativos {

    private final PedidoRepository pedidoRepository;

    public List<PedidoResponseDto> listar(){
        LocalDate hoje = LocalDate.now();
        LocalDateTime inicioDoDia = hoje.atStartOfDay();
        LocalDateTime inicioDoDiaSeguinte = hoje.plusDays(1).atStartOfDay();

        return pedidoRepository.findByStatusAndDataDesativacaoNoPeriodo(Status.DESATIVADO, inicioDoDia, inicioDoDiaSeguinte).stream()
                .map(PedidoResponseDto::fromEntity)
                .toList();
    }
}
