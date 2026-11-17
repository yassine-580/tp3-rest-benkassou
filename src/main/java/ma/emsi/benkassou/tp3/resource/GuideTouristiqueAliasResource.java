package ma.emsi.benkassou.tp3.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@RequestScoped
@Path("/guide_touristique")
@Produces(MediaType.APPLICATION_JSON)
public class GuideTouristiqueAliasResource {
    @Inject
    private GuideTouristiqueResource guide;

    @GET
    @Path("ville_ou_pays/{ville_ou_pays}")
    public Response endroitsDeVisite(@PathParam("ville_ou_pays") String lieu,
                                    @DefaultValue("2") @QueryParam("nb") String nb) {
        return guide.endroitsDeVisite(lieu, nb);
    }
}
