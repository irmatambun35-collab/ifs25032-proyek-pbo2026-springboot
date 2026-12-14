package org.delcom.ifs25032springboottelvora.adapter.ai;

import org.delcom.ifs25032springboottelvora.domain.entity.AiPackageRecommendation;
import org.delcom.ifs25032springboottelvora.domain.exception.DomainException;
import org.delcom.ifs25032springboottelvora.domain.exception.ValidationException;
import org.delcom.ifs25032springboottelvora.domain.repository.ITelecomAiService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Adapter HTTP ke API OpenAI-compatible (/chat/completions) untuk rekomendasi paket data. */
public class OpenAiTelecomService implements ITelecomAiService {
    private static final String SYSTEM = "Anda asisten manajemen layanan telekomunikasi. "
            + "Berikan rekomendasi paket data internet sesuai kebutuhan pengguna. "
            + "Gunakan HANYA nama provider dari daftar yang diberikan. "
            + "Balas HANYA dengan JSON array tanpa markdown, bentuk: "
            + "[{\"providerName\":\"teks\",\"name\":\"teks\",\"quotaMb\":1024,\"validityDays\":30,\"reason\":\"teks\"}]. "
            + "quotaMb dan validityDays adalah bilangan bulat positif (1 GB = 1024 MB).";

    private final String endpoint;
    private final String key;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10)).build();

    public OpenAiTelecomService(String endpoint, String key, String model) {
        this.endpoint = endpoint == null ? "" : endpoint.strip().replaceAll("/+$", "");
        this.key = key == null ? "" : key.strip();
        this.model = model == null ? "" : model.strip();
    }

    @Override
    public List<AiPackageRecommendation> recommendPackages(String prompt, List<String> providerNames)
            throws DomainException {
        if (endpoint.isBlank() || key.isBlank() || model.isBlank())
            throw new ValidationException("OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL belum diisi");
        String user = "Daftar provider: " + String.join(", ", providerNames) + "\nPermintaan: " + prompt;
        JSONObject body = new JSONObject().put("model", model).put("temperature", 0.2).put("messages",
                new JSONArray().put(new JSONObject().put("role", "system").put("content", SYSTEM))
                        .put(new JSONObject().put("role", "user").put("content", user)));
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(endpoint + "/chat/completions"))
                    .timeout(Duration.ofSeconds(60)).header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + key)
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() / 100 != 2)
                throw new DomainException("Layanan AI menolak permintaan (HTTP " + res.statusCode() + ")");
            String content = new JSONObject(res.body()).getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").getString("content");
            return parse(content);
        } catch (IOException | JSONException | IllegalArgumentException e) {
            throw new DomainException("Gagal memproses respons AI: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI dibatalkan");
        }
    }

    /** Mengambil JSON array dari teks (membuang pagar markdown); item tidak valid dibuang. */
    public static List<AiPackageRecommendation> parse(String content) throws DomainException {
        int s = content.indexOf('['), e = content.lastIndexOf(']');
        if (s < 0 || e < s) throw new DomainException("Respons AI bukan JSON array");
        JSONArray arr = new JSONArray(content.substring(s, e + 1));
        List<AiPackageRecommendation> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            String provider = o.optString("providerName", "").strip();
            String name = o.optString("name", "").strip();
            long quota = o.optLong("quotaMb", 0);
            int days = o.optInt("validityDays", 0);
            if (provider.isEmpty() || name.isEmpty() || quota <= 0 || days <= 0) continue;
            out.add(new AiPackageRecommendation(provider, name, quota, days, o.optString("reason", "").strip()));
        }
        return out;
    }
}
