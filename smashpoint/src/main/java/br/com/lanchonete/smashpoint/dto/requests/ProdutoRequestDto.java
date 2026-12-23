package br.com.lanchonete.smashpoint.dto.requests;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProdutoRequestDto(
        @NotBlank(message = "Campo obrigatório") String nome,
        @NotBlank(message = "Campo obrigatório") String descricao,
        @NotBlank(message = "Campo obrigatório") String categoria,
        @NotNull(message = "Campo obrigatório")
        @Positive(message = "Preço deve ser maior que zero")
        @Digits(integer = 8, fraction = 2, message = "Preço deve ter no máximo 8 dígitos inteiros e 2 casas decimais")
        BigDecimal preco
) {
}
