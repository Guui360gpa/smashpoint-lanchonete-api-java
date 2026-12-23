package br.com.lanchonete.smashpoint.model;

import br.com.lanchonete.smashpoint.exception.CategoriaInvalidaException;

public enum Categoria {
    LANCHES("Lanches"),
    SALGADOS("Salgados"),
    BEBIDAS("Bebidas"),
    SOBREMESAS("Sobremesas");

    private String categoria;

    Categoria(String categoria) {
        this.categoria = categoria;
    }

    public static Categoria fromString(String text) {
        for (Categoria categoria : Categoria.values()) {
            if (categoria.categoria.equalsIgnoreCase(text)){
                return categoria;
            }
        }
        throw new CategoriaInvalidaException("Categoria inválida: " + text + ". Valores aceitos: Lanches, Salgados, Bebidas, Sobremesas");
    }
}
