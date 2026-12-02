package io.quarkus.qe;

import jakarta.xml.bind.DatatypeConverter;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

class JavaUtils {
    static final long BIGGER_THAN_TWO_GIGABYTES = 2148532224L;
    public static String getSum(Path path) {
        try {
            final MessageDigest digest = MessageDigest.getInstance("MD5");
            try (BufferedInputStream stream = new BufferedInputStream(Files.newInputStream(path))) {
                DigestOutputStream digestStream = new DigestOutputStream(OutputStream.nullOutputStream(), digest);
                stream.transferTo(digestStream);
                return DatatypeConverter.printHexBinary(digest.digest()).toLowerCase();
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void createFile(Path path, long size) {
        try (RandomAccessFile f = new RandomAccessFile(path.toAbsolutePath().toString(), "rw")) {
            f.setLength(size);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
