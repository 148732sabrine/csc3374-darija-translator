package darija;

import com.fasterxml.jackson.databind.*;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.io.IOException;
import java.util.*;

final class LlmTranslator {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final ObjectMapper JSON = new ObjectMapper();
    String translate(String text) throws IOException, InterruptedException {
        String prompt = "ترجم للدارجة:\n" + text;
        var messages = List.of(Map.of("role", "user", "content", prompt));
        var body = Map.of("model", System.getenv().getOrDefault("LLM_MODEL", "local"),
            "messages", messages, "temperature", 0.1, "max_tokens", 1024);
        URI url = URI.create(System.getenv().getOrDefault("LLM_URL","http://127.0.0.1:8081/v1/chat/completions"));
        var request = HttpRequest.newBuilder(url).timeout(Duration.ofMinutes(3))
            .header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body))).build();
        var reply = HTTP.send(request,HttpResponse.BodyHandlers.ofString());
        if (reply.statusCode() != 200) throw new IOException("Model HTTP " + reply.statusCode());
        var choice = JSON.readTree(reply.body()).path("choices").path(0);
        String result = choice.path("message").path("content").asText("").strip();
        if (result.isBlank() || choice.path("finish_reason").asText().equals("length")) throw new IOException("Incomplete model reply");
        return result;
    }
}
