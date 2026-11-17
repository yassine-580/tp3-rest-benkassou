package ma.emsi.benkassou.tp3.llm;

import dev.langchain4j.model.chat.request.ResponseFormat;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;

import java.time.Duration;

@ApplicationScoped
public class LlmClientForGuideTouristique {
    private GuideTouristique assistant;

    public String endroitsDeVisite(String lieu, int nombre) {
        String requete = "Lieu : " + Json.createValue(lieu) + "\nNombre d'endroits : " + nombre;
        return assistant().endroitsDeVisite(requete);
    }

    private synchronized GuideTouristique assistant() {
        if (assistant == null) {
            String key = System.getenv("GEMINI_API_KEY");
            if (key == null || key.isBlank()) {
                key = System.getenv("GOOGLE_API_KEY");
            }
            if (key == null || key.isBlank()) {
                throw new ConfigurationManquante();
            }
            var model = GoogleGenAiChatModel.builder()
                    .apiKey(key)
                    .modelName(System.getenv().getOrDefault("GEMINI_MODEL", "gemini-3.5-flash"))
                    .responseFormat(ResponseFormat.JSON)
                    .timeout(Duration.ofSeconds(60))
                    .build();
            assistant = AiServices.create(GuideTouristique.class, model);
        }
        return assistant;
    }

    public static final class ConfigurationManquante extends IllegalStateException {
    }
}
