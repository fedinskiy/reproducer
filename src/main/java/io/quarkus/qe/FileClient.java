package io.quarkus.qe;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.annotation.RegisterClientHeaders;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;


@RegisterRestClient
@Path("/file")
@RegisterClientHeaders
public interface FileClient {

    @GET
    @Path("/hash")
    @Produces(MediaType.TEXT_PLAIN)
    String hash();

    @GET
    @Produces(MediaType.MULTIPART_FORM_DATA)
    @Path("/download-multipart")
    Uni<FileWrapper> downloadMultipart();

}
