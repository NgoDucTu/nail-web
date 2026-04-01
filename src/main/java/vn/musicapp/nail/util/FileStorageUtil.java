package vn.musicapp.nail.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Component
@Slf4j
public class FileStorageUtil {

    @Value("${app.upload.dir}")
    private String uploadDir;

    // Lưu file MP3 vào thư mục /uploads/tracks/{categoryId}/{uuid}.mp3
    public String saveTrack(MultipartFile file, String categoryId) throws IOException {
        String fileName = UUID.randomUUID() + ".mp3";
        Path dir = Paths.get(uploadDir, categoryId);
        Files.createDirectories(dir);

        Path dest = dir.resolve(fileName);
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

        return dest.toString();
    }

    // Xóa file khỏi disk
    public void deleteFile(String filePath) {
        try {
            boolean deleted = Files.deleteIfExists(Paths.get(filePath));
            if (!deleted) {
                log.warn("File not found for deletion: {}", filePath);
            }
        } catch (IOException e) {
            log.error("Failed to delete file: {}", filePath, e);
        }
    }

    // Lấy Resource để stream
    public Resource getResource(String filePath) {
        return new FileSystemResource(filePath);
    }
}
