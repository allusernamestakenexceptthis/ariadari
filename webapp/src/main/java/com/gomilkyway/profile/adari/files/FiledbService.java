package com.gomilkyway.profile.adari.files;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
@Service
public class FiledbService {
    private final FiledbRepository repository;
    private final Path directory;
    public FiledbService(FiledbRepository repository, @Value("${ariadari.upload-dir}") String uploadDir) {
        this.repository=repository; this.directory=Path.of(uploadDir).toAbsolutePath().normalize();
    }
    public Filedb saveFile(Filedb file) { return repository.save(file); }
    public Filedb getFile(String name) {
        return repository.findByName(name).orElseGet(() -> repository.findByName(URLEncoder.encode(name,StandardCharsets.UTF_8)).orElse(null));
    }
    public Path resolveStoredFile(String name) {
        if (name==null || !name.matches("[a-fA-F0-9]{32}")) throw new IllegalArgumentException("Invalid stored name");
        Path path=directory.resolve(name).normalize();
        if (!path.startsWith(directory) || Files.isSymbolicLink(path)) throw new IllegalArgumentException("Invalid path");
        return path;
    }
    public boolean isFileValidImage(MultipartFile file) { return file!=null && !file.isEmpty() && file.getSize()<=10L*1024*1024; }
    public String uploadImageAndSave(MultipartFile file) throws IOException {
        if (!isFileValidImage(file)) throw new IllegalArgumentException("Invalid image size");
        try (var input=ImageIO.createImageInputStream(new ByteArrayInputStream(file.getBytes()))) {
            var readers=ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IllegalArgumentException("Unsupported image");
            var reader=readers.next();
            try {
                reader.setInput(input); String format=reader.getFormatName().toLowerCase();
                if (!format.equals("png") && !format.equals("jpeg")) throw new IllegalArgumentException("PNG or JPEG required");
                if ((long)reader.getWidth(0)*reader.getHeight(0)>16_000_000L) throw new IllegalArgumentException("Image dimensions too large");
                BufferedImage image=reader.read(0);var encoded=new ByteArrayOutputStream();
                if (!ImageIO.write(image,format,encoded) || encoded.size()>10*1024*1024) throw new IllegalArgumentException("Invalid image");
                String name=UUID.randomUUID().toString().replace("-","");Files.createDirectories(directory);Path path=resolveStoredFile(name);
                Files.write(path,encoded.toByteArray(),StandardOpenOption.CREATE_NEW);
                Filedb record=new Filedb();record.setName(name+(format.equals("png")?".png":".jpg"));record.setServerFileName(name);record.setType("image/"+format);
                try { repository.save(record); } catch(RuntimeException e) { Files.deleteIfExists(path);throw e; }
                return "/uimages/"+record.getName();
            } finally { reader.dispose(); }
        }
    }
}
