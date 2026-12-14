package org.delcom.ifs25032springboottelvora.usecase;

import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;

/** Parsing angka dari input teks form dengan pesan validasi berbahasa Indonesia. */
public final class Parsers {
    private Parsers() {}

    public static long number(String text, String field) throws ValidationException {
        String t = text == null ? "" : text.strip();
        if (t.isEmpty()) throw new ValidationException(field + " wajib diisi");
        try {
            return Long.parseLong(t);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " harus berupa angka bulat");
        }
    }

    public static long nonNegative(String text, String field) throws ValidationException {
        long v = number(text, field);
        if (v < 0) throw new ValidationException(field + " tidak boleh negatif");
        return v;
    }

    public static long positive(String text, String field) throws ValidationException {
        long v = number(text, field);
        if (v <= 0) throw new ValidationException(field + " harus lebih dari 0");
        return v;
    }
}
