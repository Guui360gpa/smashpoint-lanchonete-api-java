package br.com.lanchonete.smashpoint.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProdutoRequestDto(
        @NotBlank(message = "Campo obrigatório") String nome,
        @NotBlank(message = "Campo obrigatório") String descricao,
        @NotBlank(message = "Campo obrigatório") String categoria,
        @NotNull(message = "Campo obrigatório") @Positive(message = "Preço deve ser maior que zero") Double preco
) {
}
