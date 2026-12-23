package br.com.lanchonete.smashpoint.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoRequestDto(
        @NotNull(message = "Campo obrigatório") @Positive(message = "Número da mesa deve ser positivo") Integer numeroMesa,
        @NotBlank(message = "Campo obrigatório") String cpfCliente
) {
}
