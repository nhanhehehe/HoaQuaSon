package com.trash.ecommerce.service;

import com.sun.net.httpserver.HttpServer;
import com.trash.ecommerce.entity.OcopRegistryEntry;
import com.trash.ecommerce.repository.OcopRegistryEntryRepository;
import com.trash.ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class KCPM27SecurityAndSonarTest {

    @TempDir
    Path tempDir;

    @Test
    void downloadReviewMediaReadsValidAllowedPaths() throws Exception {
        byte[] pngBytes = new byte[]{1, 2, 3, 4};
        Path reviewMediaFile = tempDir.resolve("review-media/1/image/sample.png");
        Files.createDirectories(reviewMediaFile.getParent());
        Files.write(reviewMediaFile, pngBytes);

        byte[] jpgBytes = new byte[]{5, 6, 7};
        Path legacyFile = tempDir.resolve("reviews/legacy.jpg");
        Files.createDirectories(legacyFile.getParent());
        Files.write(legacyFile, jpgBytes);

        S3Client s3Client = Mockito.mock(S3Client.class);
        R2StorageServiceImpl service = new R2StorageServiceImpl(s3Client, "bucket", "https://example.r2", "/usr/bin/ffmpeg", tempDir);

        StorageService.DocumentFile first = service.downloadReviewMedia("local:review-media/1/image/sample.png");
        assertArrayEquals(pngBytes, first.content());
        assertEquals("image/png", first.contentType());
        assertEquals("sample.png", first.fileName());

        StorageService.DocumentFile second = service.downloadReviewMedia("local:reviews/legacy.jpg");
        assertArrayEquals(jpgBytes, second.content());
        assertEquals("image/jpeg", second.contentType());
        assertEquals("legacy.jpg", second.fileName());
    }

    @Test
    void downloadReviewMediaBlocksTraversalAndPrivatePrefixes() throws Exception {
        Path secret = tempDir.getParent().resolve("secret.txt");
        Files.writeString(secret, "secret", StandardCharsets.UTF_8);

        Path sellerDoc = tempDir.resolve("seller-documents/1/id.pdf");
        Files.createDirectories(sellerDoc.getParent());
        Files.writeString(sellerDoc, "pdf-secret", StandardCharsets.UTF_8);

        S3Client s3Client = Mockito.mock(S3Client.class);
        R2StorageServiceImpl service = new R2StorageServiceImpl(s3Client, "bucket", "https://example.r2", "/usr/bin/ffmpeg", tempDir);

        assertThrows(IllegalArgumentException.class, () -> service.downloadReviewMedia("local:../secret.txt"));
        assertThrows(IllegalArgumentException.class, () -> service.downloadReviewMedia("local:review-media/../../secret.txt"));
        assertThrows(IllegalArgumentException.class, () -> service.downloadReviewMedia("local:seller-documents/1/id.pdf"));
        assertThrows(IllegalArgumentException.class, () -> service.downloadReviewMedia("local:review-media\\..\\secret.txt"));
        assertThrows(IllegalArgumentException.class, () -> service.downloadReviewMedia("local:/etc/passwd"));
        assertThrows(IllegalArgumentException.class, () -> service.downloadReviewMedia("local:review-media/a\0b.png"));
    }

    @Test
    void maybeTranscodeVideoUsesAppTempDirAndFallsBackWhenFfmpegMissing() throws Exception {
        byte[] movBytes = new byte[]{0, 0, 0, 20, 'f', 't', 'y', 'p'};
        Path videoFile = tempDir.resolve("review-media/1/video/clip.mov");
        Files.createDirectories(videoFile.getParent());
        Files.write(videoFile, movBytes);

        S3Client s3Client = Mockito.mock(S3Client.class);
        R2StorageServiceImpl service = new R2StorageServiceImpl(
                s3Client,
                "bucket",
                "https://example.r2",
                tempDir.resolve("nonexistent-ffmpeg").toString(),
                tempDir
        );

        StorageService.DocumentFile result = service.downloadReviewMedia("local:review-media/1/video/clip.mov");
        assertArrayEquals(movBytes, result.content());
        assertEquals("video/quicktime", result.contentType());
        assertEquals("clip.mov", result.fileName());

        Path appTempDir = tempDir.resolve("tmp");
        assertTrue(Files.isDirectory(appTempDir), "Video transcode should use app-owned tmp dir under uploads");
        try (Stream<Path> leftover = Files.list(appTempDir)) {
            assertEquals(0L, leftover.count(), "Temporary video files should be cleaned up in finally");
        }
    }

    @Test
    void documentFileUsesArrayContentForEqualsHashCodeAndToString() {
        StorageService.DocumentFile a = new StorageService.DocumentFile(new byte[]{1, 2, 3}, "image/png", "a.png");
        StorageService.DocumentFile b = new StorageService.DocumentFile(new byte[]{1, 2, 3}, "image/png", "a.png");
        StorageService.DocumentFile c = new StorageService.DocumentFile(new byte[]{9, 8, 7}, "image/png", "a.png");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertTrue(a.toString().contains("contentLength=3"));
    }

    @Test
    void ocopSyncNowUsesTransactionTemplateWithoutSelfInvocationTransactional() throws Exception {
        Method syncNow = OcopRegistryService.class.getMethod("syncNow");
        assertNull(syncNow.getAnnotation(Transactional.class), "syncNow should not rely on @Transactional self-invocation");

        OcopRegistryEntryRepository repo = mock(OcopRegistryEntryRepository.class);
        ProductRepository productRepo = mock(ProductRepository.class);
        TransactionTemplate txTemplate = mock(TransactionTemplate.class);
        doAnswer(invocation -> {
            Consumer<?> callback = invocation.getArgument(0);
            callback.accept(null);
            return null;
        }).when(txTemplate).executeWithoutResult(any());

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        try {
            byte[] jsonPayload = "[{\"productName\":\"Xoài cát Hòa Lộc\",\"producerName\":\"HTX Mỹ Xương\",\"province\":\"Đồng Tháp\",\"stars\":4}]"
                    .getBytes(StandardCharsets.UTF_8);
            server.createContext("/ocop.json", exchange -> {
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(200, jsonPayload.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(jsonPayload);
                }
            });
            server.start();
            String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/ocop.json";

            OcopRegistryService service = new OcopRegistryService(repo, productRepo, txTemplate, url, "json");

            Map<String, Object> result = service.syncNow();
            assertEquals(true, result.get("updated"));
            assertEquals(1, result.get("parsedCount"));
            verify(txTemplate, times(1)).executeWithoutResult(any());
            verify(repo, times(1)).deleteAllInBatch();
            verify(repo, times(1)).saveAll(argThat(iterable -> {
                var it = iterable.iterator();
                if (!it.hasNext()) {
                    return false;
                }
                OcopRegistryEntry entry = it.next();
                return "Xoài cát Hòa Lộc".equals(entry.getProductName()) && !it.hasNext();
            }));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void ocopSyncNowSkipsDbWriteWhenSourceReturnsEmpty() throws Exception {
        OcopRegistryEntryRepository repo = mock(OcopRegistryEntryRepository.class);
        ProductRepository productRepo = mock(ProductRepository.class);
        TransactionTemplate txTemplate = mock(TransactionTemplate.class);

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        try {
            byte[] jsonPayload = "[]".getBytes(StandardCharsets.UTF_8);
            server.createContext("/ocop.json", exchange -> {
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(200, jsonPayload.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(jsonPayload);
                }
            });
            server.start();
            String url = "http://127.0.0.1:" + server.getAddress().getPort() + "/ocop.json";

            OcopRegistryService service = new OcopRegistryService(repo, productRepo, txTemplate, url, "json");

            Map<String, Object> result = service.syncNow();
            assertEquals(false, result.get("updated"));
            assertEquals(0, result.get("parsedCount"));
            verifyNoInteractions(txTemplate, repo);
        } finally {
            server.stop(0);
        }
    }
}
