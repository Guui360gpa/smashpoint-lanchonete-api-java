package br.com.lanchonete.smashpoint.dto.responses;

import br.com.lanchonete.smashpoint.model.Pedido;

import java.math.BigDecimal;

public record PedidoResponseDto(
        Long id,
        int numeroMesa,
        String nomeCliente,
        BigDecimal total
) {
    public static PedidoResponseDto fromEntity(Pedido pedido) {
        return new PedidoResponseDto(
                pedido.getId(),
                pedido.getNumeroMesa(),
                pedido.getCliente().getNome(),
                pedido.getTotal()
        );
    }
}
