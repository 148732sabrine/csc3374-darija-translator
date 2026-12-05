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
    private static final String INSTRUCTION = """
        Translate the source text into natural Moroccan Darija, written in Arabic script.
        Preserve its meaning, names, numbers and question or statement form.
        Output only the translation. Examples of the intended dialect:
        How much does this cost? → بشحال هادا؟
        I am going home now. → أنا غادي للدار دابا.
        We have a lot of work today. → عندنا بزاف ديال الخدمة اليوم.
        """;

    String translate(String text) throws IOException, InterruptedException {
        var messages = List.of(Map.of("role","system","content",INSTRUCTION), Map.of("role","user","content",text));
        var body = Map.of("model",System.getenv().getOrDefault("LLM_MODEL","local"),
            "messages",messages,"temperature",0.1,"max_tokens",1024,"chat_template_kwargs", Map.of("enable_thinking",false));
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
