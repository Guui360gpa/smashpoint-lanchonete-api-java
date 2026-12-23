package br.com.lanchonete.smashpoint.dto.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ItemPedidoRequestDto(
        @NotNull(message = "Campo obrigatório") Long idPedido,
        @NotNull(message = "Campo obrigatório") Long idProduto,
        @NotNull(message = "Campo obrigatório")
        @Min(value = 1, message = "Quantidade deve estar entre 1 e 99")
        @Max(value = 99, message = "Quantidade deve estar entre 1 e 99")
        Integer quantidade
) {
}
