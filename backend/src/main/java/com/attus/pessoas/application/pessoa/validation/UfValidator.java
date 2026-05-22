package com.attus.pessoas.application.pessoa.validation;

import java.util.Set;

public final class UfValidator {

    private static final Set<String> UFS = Set.of(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA", "PB",
            "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");

    private UfValidator() {
    }

    public static boolean isValid(String uf) {
        return uf != null && UFS.contains(uf.toUpperCase());
    }
}
