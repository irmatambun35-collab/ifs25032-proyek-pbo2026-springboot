package org.delcom.ifs25032springboottelvora.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25032springboottelvora.adapter.ai.OpenAiTelecomService;
import org.delcom.ifs25032springboottelvora.domain.entity.AiPackageRecommendation;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OpenAiTelecomServiceTest {
    private HttpServer server;
    private volatile int status = 200;
    private volatile String responseBody = "";
    private volatile long delayMs = 0;
    private volatile String lastAuth;
    private volatile String lastBody;

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/chat/completions", ex -> {
            lastAuth = ex.getRequestHeaders().getFirst("Authorization");
            lastBody = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            if (delayMs > 0) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
            byte[] b = responseBody.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, b.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(b);
            }
        });
        server.start();
    }

    @AfterEach
    void stop() {
        try {
            server.stop(0);
        } catch (RuntimeException ignored) {
            // sudah berhenti
        }
    }

    private String endpoint() { return "http://127.0.0.1:" + server.getAddress().getPort(); }

    private static String completion(String content) {
        return new JSONObject().put("choices", new JSONArray().put(new JSONObject()
                .put("message", new JSONObject().put("content", content)))).toString();
    }

    private OpenAiTelecomService service() { return new OpenAiTelecomService(endpoint() + "/", " key ", " model-x "); }

    @Test
    void validResponseWithMarkdownFence() throws Exception {
        String arr = "[{\"providerName\":\"Telkomsel\",\"name\":\"Paket 5 GB\",\"quotaMb\":5120,"
                + "\"validityDays\":30,\"reason\":\"Cocok\"}]";
        responseBody = completion("```json\n" + arr + "\n```");
        List<AiPackageRecommendation> r = service().recommendPackages("streaming", List.of("Telkomsel", "XL"));
        assertEquals(1, r.size());
        assertEquals("Paket 5 GB", r.get(0).name());
        assertEquals(5120, r.get(0).quotaMb());
        assertEquals("Bearer key", lastAuth);
        assertTrue(lastBody.contains("Daftar provider: Telkomsel, XL"));
        assertTrue(lastBody.contains("model-x"));
    }

    @Test
    void emptyArrayIsReturnedAsEmptyList() throws Exception {
        responseBody = completion("[]");
        assertTrue(service().recommendPackages("x", List.of()).isEmpty());
    }

    @Test
    void failures() {
        status = 500;
        responseBody = "error";
        DomainException http = assertThrows(DomainException.class, () -> service().recommendPackages("x", List.of()));
        assertTrue(http.getMessage().contains("HTTP 500"));

        status = 200;
        responseBody = "not json";
        assertTrue(assertThrows(DomainException.class, () -> service().recommendPackages("x", List.of()))
                .getMessage().contains("Gagal memproses"));

        responseBody = completion("tidak ada array di sini");
        assertTrue(assertThrows(DomainException.class, () -> service().recommendPackages("x", List.of()))
                .getMessage().contains("bukan JSON array"));

        responseBody = completion("[{]");
        assertTrue(assertThrows(DomainException.class, () -> service().recommendPackages("x", List.of()))
                .getMessage().contains("Gagal memproses"));
    }

    @Test
    void configurationMustBeComplete() {
        assertThrows(ValidationException.class, () -> new OpenAiTelecomService(null, "k", "m").recommendPackages("x", List.of()));
        assertThrows(ValidationException.class, () -> new OpenAiTelecomService("http://x", null, "m").recommendPackages("x", List.of()));
        assertThrows(ValidationException.class, () -> new OpenAiTelecomService("http://x", " ", "m").recommendPackages("x", List.of()));
        assertThrows(ValidationException.class, () -> new OpenAiTelecomService("http://x", "k", null).recommendPackages("x", List.of()));
        assertThrows(ValidationException.class, () -> new OpenAiTelecomService("http://x", "k", " ").recommendPackages("x", List.of()));
    }

    @Test
    void invalidUriAndUnreachableServer() {
        assertThrows(DomainException.class,
                () -> new OpenAiTelecomService("not a uri", "k", "m").recommendPackages("x", List.of()));
        OpenAiTelecomService svc = service();
        server.stop(0);
        assertThrows(DomainException.class, () -> svc.recommendPackages("x", List.of()));
    }

    @Test
    void interruptedRequestIsCancelled() {
        responseBody = completion("[]");
        delayMs = 300;
        Thread.currentThread().interrupt();
        try {
            DomainException e = assertThrows(DomainException.class, () -> service().recommendPackages("x", List.of()));
            assertTrue(e.getMessage().contains("dibatalkan"));
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void parseFiltersInvalidItemsAndMalformedText() throws Exception {
        String content = "Berikut: [5, null, {\"providerName\":\"\",\"name\":\"A\",\"quotaMb\":1,\"validityDays\":1},"
                + "{\"providerName\":\"T\",\"name\":\" \",\"quotaMb\":1,\"validityDays\":1},"
                + "{\"providerName\":\"T\",\"name\":\"A\",\"quotaMb\":0,\"validityDays\":1},"
                + "{\"providerName\":\"T\",\"name\":\"A\",\"quotaMb\":1,\"validityDays\":0},"
                + "{\"providerName\":\" T \",\"name\":\" Ok \",\"quotaMb\":2048,\"validityDays\":7}] selesai";
        List<AiPackageRecommendation> r = OpenAiTelecomService.parse(content);
        assertEquals(1, r.size());
        assertEquals("T", r.get(0).providerName());
        assertEquals("Ok", r.get(0).name());
        assertEquals("", r.get(0).reason());
        assertThrows(DomainException.class, () -> OpenAiTelecomService.parse("tanpa kurung"));
        assertThrows(DomainException.class, () -> OpenAiTelecomService.parse("] ["));
    }
}
