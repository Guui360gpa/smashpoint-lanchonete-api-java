package br.com.lanchonete.smashpoint.service.itempedido;

import br.com.lanchonete.smashpoint.dto.responses.ItemPedidoResponseDto;
import br.com.lanchonete.smashpoint.exception.ItemPedidoNaoEncontradoException;
import br.com.lanchonete.smashpoint.exception.PedidoInativoException;
import br.com.lanchonete.smashpoint.model.ItemPedido;
import br.com.lanchonete.smashpoint.model.Pedido;
import br.com.lanchonete.smashpoint.model.Status;
import br.com.lanchonete.smashpoint.repository.ItemPedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class RemoverItemPedido {

    private final ItemPedidoRepository itemPedidoRepository;

    public ItemPedidoResponseDto remover(Long idItemPedido){
        ItemPedido item = itemPedidoRepository.findById(idItemPedido)
                .orElseThrow(() -> new ItemPedidoNaoEncontradoException("Item do pedido não encontrado"));

        Pedido pedido = item.getPedido();

        if (pedido.getStatus().equals(Status.DESATIVADO)){
            throw new PedidoInativoException("Pedido inativo para remoção de item");
        }

        ItemPedidoResponseDto resposta = ItemPedidoResponseDto.fromEntity(item);

        // orphanRemoval = true em Pedido.itens: remover da lista apaga o item no commit
        pedido.getItens().remove(item);

        return resposta;
    }
}
