package darija;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.io.IOException;
import java.util.Map;

@Path("/translate")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TranslatorResource {
    public record Input(String text) {}
    private final LlmTranslator model = new LlmTranslator();

    @POST
    public Response translate(Input input) {
        String text = input == null || input.text() == null ? "" : input.text().strip();
        if (text.isEmpty() || text.length() > 2000)
            return error(400, "Enter between 1 and 2000 characters.");
        try { return Response.ok(Map.of("translation", model.translate(text))).build(); }
        catch (IOException ex) { return error(502, "The translation model is unavailable."); }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return error(503, "Translation interrupted.");
        }
    }

    private Response error(int code, String message) {
        return Response.status(code).entity(Map.of("error", message)).build();
    }
}
