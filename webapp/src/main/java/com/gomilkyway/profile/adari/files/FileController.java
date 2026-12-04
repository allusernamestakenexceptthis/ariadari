package com.gomilkyway.profile.adari.files;
import java.nio.file.Files;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
@Controller
public class FileController {
    private final FiledbService service;
    public FileController(FiledbService service) { this.service=service; }
    @GetMapping("/uimages/{filename}")
    public ResponseEntity<FileSystemResource> serveFile(@PathVariable String filename) {
        Filedb record=service.getFile(filename);
        if(record==null || !java.util.Set.of("image/jpeg","image/jpg","image/png").contains(record.getType())) return ResponseEntity.notFound().build();
        try {
            var path=service.resolveStoredFile(record.getServerFileName());
            if(!Files.isRegularFile(path)) return ResponseEntity.notFound().build();
            return ResponseEntity.ok().contentType(MediaType.parseMediaType(record.getType())).header("X-Content-Type-Options","nosniff").body(new FileSystemResource(path));
        } catch(IllegalArgumentException e) { return ResponseEntity.notFound().build(); }
    }
}
