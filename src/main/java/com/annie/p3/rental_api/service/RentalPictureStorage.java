package com.annie.p3.rental_api.service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.extern.slf4j.Slf4j;

/** Stocke les images des annonces sous un nom généré par le serveur. */
@Service
@Slf4j
public class RentalPictureStorage {

    /**
     * Limite la recherche aux noms générés par ce service, sans segment de
     * répertoire.
     */
    private static final Pattern FILENAME = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|gif)");

    private final Path directory;

    /**
     * Résout le dossier de stockage.
     *
     * @param directory chemin absolu ou relatif au répertoire de travail de
     *                  l’application
     */
    public RentalPictureStorage(@Value("${rental.pictures.directory:rental-pictures}") String directory) {
        this.directory = Path.of(directory).toAbsolutePath().normalize();
    }

    /**
     * Détecte le format du fichier à partir de son contenu et le copie sous un nom
     * généré.
     *
     * @param picture fichier JPEG, PNG ou GIF envoyé par le client
     * @return nom généré, extension comprise
     * @throws ResponseStatusException avec le statut HTTP 400 si le fichier est
     *                                 vide ou de format non pris en charge
     * @throws UncheckedIOException    si le fichier ne peut pas être lu ou stocké
     */
    public String store(MultipartFile picture) {
        log.info("Entrée dans RentalPictureStorage.store");
        log.debug("Enregistrement de l’image de l’annonce (tailleOctets={})", picture.getSize());
        String extension = detectExtension(picture);
        String filename = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(directory);
            try (var input = picture.getInputStream()) {
                Files.copy(input, directory.resolve(filename));
            }
            return filename;
        } catch (IOException exception) {
            if (!(exception instanceof FileAlreadyExistsException)) {
                discard(filename, exception);
            }
            throw new UncheckedIOException("Could not store rental picture", exception);
        }
    }

    /**
     * Recherche une image et déduit son type MIME à partir de son extension.
     *
     * @param filename nom généré lors du stockage, extension comprise
     * @return image et type MIME, ou résultat vide si le nom est invalide ou si le
     *         fichier est introuvable
     */
    public Optional<Picture> find(String filename) {
        log.info("Entrée dans RentalPictureStorage.find");
        log.debug("Recherche d'une image stockée");
        var matcher = FILENAME.matcher(filename);
        if (!matcher.matches()) {
            log.debug("Nom de fichier invalide");
            return Optional.empty();
        }
        Path path = directory.resolve(filename);
        if (!Files.isRegularFile(path)) {
            log.debug("Image introuvable ou indisponible (fichier={})", filename);
            return Optional.empty();
        }
        MediaType mediaType = switch (matcher.group(1)) {
            case "jpg" -> MediaType.IMAGE_JPEG;
            case "png" -> MediaType.IMAGE_PNG;
            default -> MediaType.IMAGE_GIF;
        };
        log.debug("Image trouvée (fichier={}, typeMime={})", filename, mediaType);
        return Optional.of(new Picture(new FileSystemResource(path), mediaType));
    }

    /**
     * Tente de supprimer le fichier après un échec.
     *
     * @param filename nom généré lors du stockage, extension comprise
     * @param failure  erreur initiale à laquelle rattacher l’éventuelle erreur de
     *                 nettoyage
     */
    public void discard(String filename, Throwable failure) {
        log.info("Entrée dans RentalPictureStorage.discard");
        log.debug("Suppression de l’image stockée après un échec");
        try {
            if (Files.deleteIfExists(directory.resolve(filename))) {
                log.debug("Image supprimée");
            }
        } catch (IOException exception) {
            log.debug("La suppression de l'image a échoué");
            failure.addSuppressed(exception);
        }
    }

    /**
     * Détermine l’extension de stockage à partir de la signature du fichier lue par
     * {@link ImageIO}.
     *
     * @param picture fichier image reçu dans la requête multipart
     * @return extension sans point parmi {@code jpg}, {@code png} et {@code gif}
     * @throws ResponseStatusException avec le statut HTTP 400 si le fichier est
     *         vide ou si son format est inconnu ou non pris en charge
     * @throws UncheckedIOException si une erreur d’entrée-sortie survient pendant
     *         la détection du format
     */
    private String detectExtension(MultipartFile picture) {
        log.info("Entrée dans RentalPictureStorage.detectExtension");
        log.debug("Vérification de la signature de l’image envoyée");
        if (!picture.isEmpty()) {
            try (var stream = picture.getInputStream(); var input = new MemoryCacheImageInputStream(stream)) {
                Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
                if (readers.hasNext()) {
                    ImageReader reader = readers.next();
                    try {
                        String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                        log.debug("Format d’image détecté (format={})", format);
                        switch (format) {
                            case "jpeg":
                                return "jpg";
                            case "png":
                                return "png";
                            case "gif":
                                return "gif";
                        }
                    } finally {
                        reader.dispose();
                    }
                }
            } catch (IOException exception) {
                throw new UncheckedIOException("Could not read rental picture", exception);
            }
        }
        log.debug("Image rejetée (fichier vide ou format non pris en charge)");
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "picture must be a JPEG, PNG or GIF image");
    }

    /**
     * Image stockée et type MIME à utiliser dans la réponse HTTP.
     *
     * @param resource  ressource qui donne accès au fichier
     * @param mediaType type MIME de l’image
     */
    public record Picture(Resource resource, MediaType mediaType) {
    }
}
