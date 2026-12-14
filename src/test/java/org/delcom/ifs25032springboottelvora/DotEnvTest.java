package org.delcom.ifs25032springboottelvora;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {
    private static final String[] KEYS = {"TELVORA_TEST_A", "TELVORA_TEST_B", "TELVORA_TEST_C", "TELVORA_TEST_D",
            "TELVORA_TEST_E", "TELVORA_TEST_F", "TELVORA_TEST_G"};
    @TempDir Path tmp;

    @AfterEach
    void cleanup() {
        for (String k : KEYS) System.clearProperty(k);
    }

    @Test
    void loadsKeysAndHandlesQuotes() throws Exception {
        Path env = tmp.resolve(".env");
        Files.writeString(env, String.join("\n",
                "# komentar", "", "TELVORA_TEST_A=hello", "TELVORA_TEST_B = \"quoted value\"",
                "TELVORA_TEST_C='single'", "TELVORA_TEST_D=\"unterminated", "TELVORA_TEST_E='mismatch\"",
                "TELVORA_TEST_F=x", "TELVORA_TEST_G=", "=novalue", "noequals", "PATH=jangan-timpa"));
        DotEnv.load(env);
        assertEquals("hello", System.getProperty("TELVORA_TEST_A"));
        assertEquals("quoted value", System.getProperty("TELVORA_TEST_B"));
        assertEquals("single", System.getProperty("TELVORA_TEST_C"));
        assertEquals("\"unterminated", System.getProperty("TELVORA_TEST_D"));
        assertEquals("'mismatch\"", System.getProperty("TELVORA_TEST_E"));
        assertEquals("x", System.getProperty("TELVORA_TEST_F"));
        assertEquals("", System.getProperty("TELVORA_TEST_G"));
        assertNull(System.getProperty("PATH"));

        Files.writeString(env, "TELVORA_TEST_A=berubah");
        DotEnv.load(env); // properti yang sudah ada tidak ditimpa
        assertEquals("hello", System.getProperty("TELVORA_TEST_A"));
    }

    @Test
    void missingFileIsIgnoredAndUnreadableFileFails() throws Exception {
        DotEnv.load(tmp.resolve("tidak-ada"));
        Path bad = tmp.resolve("bad.env");
        Files.write(bad, new byte[]{(byte) 0xC3, (byte) 0x28});
        assertThrows(IllegalStateException.class, () -> DotEnv.load(bad));
        assertDoesNotThrow((org.junit.jupiter.api.function.Executable) DotEnv::load);
    }
}
