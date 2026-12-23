package br.com.lanchonete.smashpoint.service.itempedido;

import br.com.lanchonete.smashpoint.dto.responses.ItemPedidoResponseDto;
import br.com.lanchonete.smashpoint.exception.PedidoNaoEncontradoException;
import br.com.lanchonete.smashpoint.repository.ItemPedidoRepository;
import br.com.lanchonete.smashpoint.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ListarItensPedidos {

    private final ItemPedidoRepository itemPedidoRepository;
    private final PedidoRepository pedidoRepository;

    public List<ItemPedidoResponseDto> listar(Long idPedido){
        if (!pedidoRepository.existsById(idPedido)) {
            throw new PedidoNaoEncontradoException("Pedido não encontrado");
        }

        return itemPedidoRepository.findByPedidoId(idPedido).stream()
                .map(ItemPedidoResponseDto::fromEntity)
                .toList();
    }
}
