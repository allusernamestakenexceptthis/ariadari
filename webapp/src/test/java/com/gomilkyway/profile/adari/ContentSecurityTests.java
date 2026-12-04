package com.gomilkyway.profile.adari;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.file.Path;
import org.springframework.mock.web.MockMultipartFile;
import com.gomilkyway.profile.adari.files.*;
import com.gomilkyway.profile.adari.pages.*;
import com.gomilkyway.profile.adari.utils.SanitizingUtil;

class ContentSecurityTests {
    @TempDir Path directory;
    @Test void htmlPolicyRemovesExecutableMarkupButPreservesFormatting() {
        String safe=SanitizingUtil.safeHtml("<p>Hello <strong>world</strong><script>alert(1)</script><img src=x onerror=alert(1)><a href=javascript:alert(1)>click</a></p>");
        assertThat(safe).contains("<strong>world</strong>").doesNotContain("<script","onerror","javascript:");
    }
    @Test void publicDtoDoesNotContainAuditingFields() {
        Page page=new Page();page.setId(1L);page.setTitle("Title");page.setContent("<p>Text</p>");page.setCreatedBy("private-user");
        PublicPage dto=PublicPage.from(page);
        assertThat(dto.toString()).doesNotContain("private-user","createdBy");
        assertThat(dto.content()).isEqualTo("<p>Text</p>");
    }
    @Test void imageMimeSpoofingIsRejected() {
        FiledbService service=new FiledbService(mock(FiledbRepository.class),directory.toString());
        var file=new MockMultipartFile("file","image.png","image/png","<script>bad</script>".getBytes());
        assertThatThrownBy(()->service.uploadImageAndSave(file)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test void databaseImagePathCannotEscapeUploadDirectory() {
        FiledbService service=new FiledbService(mock(FiledbRepository.class),directory.toString());
        assertThatThrownBy(()->service.resolveStoredFile("../../etc/passwd")).isInstanceOf(IllegalArgumentException.class);
        assertThat(service.resolveStoredFile("a".repeat(32)).startsWith(directory)).isTrue();
    }
    @Test void realPngCanBeUploadedWithoutTrustingOriginalFilename() throws Exception {
        FiledbRepository repository=mock(FiledbRepository.class);FiledbService service=new FiledbService(repository,directory.toString());
        var out=new java.io.ByteArrayOutputStream();javax.imageio.ImageIO.write(new java.awt.image.BufferedImage(2,2,java.awt.image.BufferedImage.TYPE_INT_RGB),"png",out);
        String url=service.uploadImageAndSave(new MockMultipartFile("file","../../evil.php","application/octet-stream",out.toByteArray()));
        assertThat(url).matches("/uimages/[a-f0-9]{32}\\.png");
        verify(repository).save(any(Filedb.class));
    }
}
