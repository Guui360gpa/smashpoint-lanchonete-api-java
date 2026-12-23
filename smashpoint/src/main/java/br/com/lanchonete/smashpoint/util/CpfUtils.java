package br.com.lanchonete.smashpoint.util;

public final class CpfUtils {

    private CpfUtils() {}

    /**
     * Remove pontos, traço e qualquer outro caractere que não seja dígito,
     * para que "123.456.789-09" e "12345678909" sejam tratados como o mesmo CPF.
     */
    public static String normalizar(String cpf) {
        return cpf == null ? null : cpf.replaceAll("\\D", "");
    }
}
