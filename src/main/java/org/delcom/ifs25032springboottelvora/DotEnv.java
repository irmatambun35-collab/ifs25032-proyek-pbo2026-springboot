package org.delcom.ifs25032springboottelvora;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Memuat file .env ke system properties sebelum Spring Boot start (env OS tetap diutamakan). */
public final class DotEnv {
    private DotEnv() {}

    public static void load() { load(Path.of(".env")); }

    static void load(Path path) {
        if (!Files.isRegularFile(path)) return;
        try {
            for (String raw : Files.readAllLines(path)) {
                String line = raw.strip();
                int eq = line.indexOf('=');
                if (line.isEmpty() || line.startsWith("#") || eq <= 0) continue;
                String key = line.substring(0, eq).strip();
                String value = unquote(line.substring(eq + 1).strip());
                if (System.getenv(key) == null && System.getProperty(key) == null) {
                    System.setProperty(key, value);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca .env", e);
        }
    }

    private static String unquote(String value) {
        boolean quoted = value.length() >= 2
                && (value.startsWith("\"") && value.endsWith("\"") || value.startsWith("'") && value.endsWith("'"));
        return quoted ? value.substring(1, value.length() - 1) : value;
    }
}
