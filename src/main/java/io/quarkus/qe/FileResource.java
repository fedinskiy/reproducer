package io.quarkus.qe;

import io.quarkus.logging.Log;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.File;
import java.util.Optional;

@Path("/file")
public class FileResource {
    private static final String DEFAULT_FOLDER = System.getProperty("java.io.tmpdir");
    private final File file;

    public FileResource(@ConfigProperty(name = "client.filepath") Optional<String> folder) {
        file = folder.or(() -> Optional.of(DEFAULT_FOLDER))
                .stream()
                .map(existing -> java.nio.file.Path.of(existing).resolve("server.txt").toAbsolutePath())
                .peek(path -> JavaUtils.createFile(path, JavaUtils.BIGGER_THAN_TWO_GIGABYTES))
                .map(java.nio.file.Path::toFile)
                .findFirst().orElseThrow(() -> new RuntimeException("server.txt creation failed!."));
    }


    @GET
    @Produces(MediaType.MULTIPART_FORM_DATA)
    @Path("/download-multipart")
    public FileWrapper downloadMultipart() {
        FileWrapper wrapper = new FileWrapper();
        wrapper.file = file;
        wrapper.name = file.getName();
        return wrapper;
    }

    @GET
    @Path("/hash")
    @Produces(MediaType.TEXT_PLAIN)
    public String getHashSum() {
        Log.info("Hashing path " + file.getAbsolutePath());
        return JavaUtils.getSum(file.getAbsoluteFile().toPath());
    }
}
