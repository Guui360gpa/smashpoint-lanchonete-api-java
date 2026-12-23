package br.com.lanchonete.smashpoint.service.pedido;

import br.com.lanchonete.smashpoint.dto.responses.PedidoResponseDto;
import br.com.lanchonete.smashpoint.model.Status;
import br.com.lanchonete.smashpoint.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ListarPedidosAtivos {

    private final PedidoRepository pedidoRepository;

    public List<PedidoResponseDto> listar(){
        return pedidoRepository.findByStatus(Status.ATIVADO).stream()
                .map(PedidoResponseDto::fromEntity)
                .toList();
    }

}
