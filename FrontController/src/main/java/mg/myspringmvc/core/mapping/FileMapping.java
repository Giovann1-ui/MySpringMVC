package mg.myspringmvc.core.mapping;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

//? UN FICHIER ENVOYE PAR UN FORMULAIRE | nom, type et contenu
public class FileMapping {
    private static final String DEFAULT_UPLOAD_DIRECTORY = "/tmp/uploads";
    private static String uploadDirectory = DEFAULT_UPLOAD_DIRECTORY;

    private String filename;
    private String mimeType;
    private String targetDirectory = "";
    private byte[] data;

    public static void configureUploadDirectory(String directory) {
        if (directory != null && !directory.isBlank()) {
            uploadDirectory = directory.trim();
        }
    }

    //? NOM UNIQUE ET SANS DANGER | photo.png -> photo_<uuid>.png
    private void generateName() {
        if (filename == null || filename.isEmpty()) {
            filename = "filename_placeholder";
        }

        // le nom vient du client : on enleve les dossiers ("../../x.jsp" -> "x.jsp") et les caracteres speciaux
        filename = filename.substring(Math.max(filename.lastIndexOf('/'), filename.lastIndexOf('\\')) + 1);
        filename = filename.replaceAll("[^\\p{L}\\p{M}\\p{N}._-]", "_");

        String extension = "";
        int lastIndex = filename.lastIndexOf(".");

        if (lastIndex != -1) {
            extension = filename.substring(lastIndex); 
            filename = filename.substring(0, lastIndex);
        }

        String ender = UUID.randomUUID().toString();
        this.filename = filename + "_" + ender + extension;
    }

    //? ENREGISTRE LE FICHIER | uploadDirectory/targetDirectory/nom, getFilename() donne ensuite le nom enregistre
    public void persistFile() {
        if (data == null) {
            throw new RuntimeException("No data in the file");
        }
        
        generateName();

        // preview -> where is /tmp on ubuntu ? | /tmp/uploads/test/filename_1234.png
        Path root = Path.of(uploadDirectory).toAbsolutePath().normalize();
        Path destination = Path.of(root.toString(), targetDirectory, filename).normalize();
        if (!destination.startsWith(root)) {
            throw new IllegalArgumentException("Target directory outside of the upload directory : " + targetDirectory);
        }

        try {
            Files.createDirectories(destination.getParent());
            Files.write(destination, data);
        } catch (IOException e) {
            // ne pas cacher l'erreur : sinon le controller croit que le fichier est enregistre
            throw new UncheckedIOException("Cannot save the file " + destination, e);
        }
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public String getTargetDirectory() {
        return targetDirectory;
    }

    public void setTargetDirectory(String targetDirectory) {
        this.targetDirectory = targetDirectory;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}