package ma.emsi.benkassou.tp3.resource;

import ma.emsi.benkassou.tp3.llm.LlmClientForGuideTouristique;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.io.StringReader;
import java.util.Set;
import java.util.logging.Logger;

@RequestScoped
@Path("/guide")
@Produces(MediaType.APPLICATION_JSON)
public class GuideTouristiqueResource {
    private static final Logger LOG = Logger.getLogger(GuideTouristiqueResource.class.getName());
    private static final Set<String> CHAMPS = Set.of("ville_ou_pays", "endroits_a_visiter", "prix_moyen_repas");

    @Inject
    private LlmClientForGuideTouristique client;

    /**
     * Retourne des idées de visite et une estimation du prix d'un repas.
     * @param lieu le nom d'une ville ou d'un pays
     * @param nb le nombre de lieux à retourner (par défaut 2)
     * @return le guide au format JSON ou un message d'erreur
     */
    @GET
    @Path("lieu/{ville_ou_pays}")
    public Response endroitsDeVisite(@PathParam("ville_ou_pays") String lieu,
                                    @DefaultValue("2") @QueryParam("nb") String nb) {
        if (lieu == null || lieu.isBlank() || lieu.length() > 120) {
            return erreur(400, "Indiquez une ville ou un pays (120 caractères au plus).");
        }
        int nombre;
        try {
            nombre = Integer.parseInt(nb);
        } catch (NumberFormatException e) {
            return erreur(400, "Le paramètre nb doit être un entier entre 1 et 10.");
        }
        if (nombre < 1 || nombre > 10) {
            return erreur(400, "Le paramètre nb doit être un entier entre 1 et 10.");
        }
        try {
            String resultat = client.endroitsDeVisite(lieu.strip(), nombre);
            return Response.ok(lireGuide(resultat, nombre)).build();
        } catch (LlmClientForGuideTouristique.ConfigurationManquante e) {
            return erreur(503, "Le guide est indisponible. Vérifiez la configuration Gemini de Payara.");
        } catch (RuntimeException e) {
            LOG.warning("Échec du guide Gemini : " + e.getClass().getSimpleName());
            return erreur(502, "Gemini n'a pas retourné de guide exploitable.");
        }
    }

    private static JsonObject lireGuide(String resultat, int nombre) {
        try (var lecteur = Json.createReader(new StringReader(resultat))) {
            JsonObject guide = lecteur.readObject();
            if (!guide.keySet().equals(CHAMPS) || guide.getString("ville_ou_pays").isBlank()
                    || guide.getString("prix_moyen_repas").isBlank()) {
                throw new IllegalArgumentException("Champs du guide invalides.");
            }
            JsonArray lieux = guide.getJsonArray("endroits_a_visiter");
            if (lieux.size() != nombre
                    || lieux.stream().anyMatch(lieu -> !(lieu instanceof JsonString texte)
                            || texte.getString().isBlank())) {
                throw new IllegalArgumentException("Liste des lieux invalide.");
            }
            return guide;
        }
    }

    private static Response erreur(int code, String message) {
        return Response.status(code)
                .entity(Json.createObjectBuilder().add("erreur", message).build()).build();
    }
}
