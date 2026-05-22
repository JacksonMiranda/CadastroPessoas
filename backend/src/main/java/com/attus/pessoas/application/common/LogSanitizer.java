package com.attus.pessoas.application.common;

public final class LogSanitizer {

    private LogSanitizer() {
    }

    public static String maskCpf(String cpf) {
        if (cpf == null || cpf.length() < 3) {
            return "***";
        }
        return "***" + cpf.substring(cpf.length() - 3);
    }
}
