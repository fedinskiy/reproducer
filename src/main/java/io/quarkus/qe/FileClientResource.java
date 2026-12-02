package io.quarkus.qe;

import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("/file-client")
public class FileClientResource {
    private final FileClient client;

    @Inject
    public FileClientResource(@RestClient FileClient client) {
        this.client = client;
    }

    @GET
    @Path("/hash")
    public String hash() {
        return client.hash();
    }


    @GET
    @Path("/download-multipart")
    public Uni<String> downloadMultipart() {
        return client.downloadMultipart()
                .map(wrapper -> wrapper.file.toPath())
                .map(java.nio.file.Path::toAbsolutePath)
                .map(JavaUtils::getSum);
    }
}
