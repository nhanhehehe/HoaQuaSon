package com.trash.ecommerce.controller;

import com.trash.ecommerce.dto.FarmingLogRequest;
import com.trash.ecommerce.dto.FarmingLogResponse;
import com.trash.ecommerce.service.FarmingJournalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.trash.ecommerce.entity.Users;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/farming-journal")
@RequiredArgsConstructor
public class FarmingJournalController {

    private static final Path UPLOAD_DIR = Paths.get("uploads", "farming").toAbsolutePath().normalize();
    private static final Pattern SAFE_FILENAME_PATTERN = Pattern.compile("^[\\w.-]{1,255}$");
    private static final String KEY_SUCCESS = "success";
    private static final String KEY_ERROR = "error";
    private static final String EXT_JPG = ".jpg";
    private static final String EXT_JPEG = ".jpeg";
    private static final String EXT_PNG = ".png";
    private static final String EXT_GIF = ".gif";
    private static final String EXT_WEBP = ".webp";
    private static final String EXT_MP4 = ".mp4";
    private static final String EXT_WEBM = ".webm";
    private static final String EXT_MOV = ".mov";

    private static final Map<String, String> CONTENT_TYPE_EXTENSIONS = Map.of(
            "image/jpeg", EXT_JPG,
            "image/png", EXT_PNG,
            "image/gif", EXT_GIF,
            "image/webp", EXT_WEBP,
            "video/mp4", EXT_MP4,
            "video/webm", EXT_WEBM,
            "video/quicktime", EXT_MOV
    );

    private final FarmingJournalService farmingJournalService;
    private final ObjectMapper objectMapper;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createEntry(
            @AuthenticationPrincipal Users user,
            @RequestPart(value = "data", required = false) String dataJson,
            @RequestParam(value = "batchId", required = false) String batchId,
            @RequestParam(value = "note", required = false) String note,
            @RequestParam(value = "activityType", required = false) String activityType,
            @RequestParam(value = "weatherCondition", required = false) String weatherCondition,
            @RequestPart(value = "image", required = false) MultipartFile image) {

        FarmingLogRequest request;
        if (dataJson != null && !dataJson.isEmpty()) {
            // Supports JSON "data" part (Postman / structured clients)
            try {
                request = objectMapper.readValue(dataJson, FarmingLogRequest.class);
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Invalid data JSON"));
            }
        } else {
            // Supports individual form fields (frontend FormData)
            request = FarmingLogRequest.builder()
                    .batchId(batchId)
                    .note(note)
                    .activityType(activityType)
                    .weatherCondition(weatherCondition)
                    .build();
        }

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            String safeExtension = resolveSafeExtension(image.getOriginalFilename(), image.getContentType());
            if (safeExtension == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        KEY_SUCCESS, false,
                        KEY_ERROR, "Invalid file name or unsupported file type"
                ));
            }
            String filename = UUID.randomUUID() + safeExtension;
            try {
                Path uploadDir = UPLOAD_DIR;
                Files.createDirectories(uploadDir);
                Path target = uploadDir.resolve(filename).normalize();
                if (!target.startsWith(uploadDir)) {
                    return ResponseEntity.badRequest().body(Map.of(
                            KEY_SUCCESS, false,
                            KEY_ERROR, "Invalid file path"
                    ));
                }
                try (InputStream inputStream = image.getInputStream()) {
                    Files.copy(inputStream, target, StandardCopyOption.REPLACE_EXISTING);
                }
                imageUrl = "/uploads/farming/" + filename;
            } catch (Exception e) {
                // Log but don't fail the entire request
                imageUrl = null;
            }
        }

        FarmingLogResponse response = farmingJournalService.createEntry(user.getId(), request, imageUrl);
        return ResponseEntity.ok(Map.of("success", true, "data", response));
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<Map<String, Object>> getByBatch(@PathVariable String batchId) {
        List<FarmingLogResponse> logs = farmingJournalService.getByBatchId(batchId);
        return ResponseEntity.ok(Map.of("success", true, "data", logs));
    }

    @GetMapping("/media")
    public ResponseEntity<Resource> getMediaByUrl(
            @RequestParam("url") String mediaUrl,
            @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader) {
        try {
            MediaFile mediaFile = resolveMediaFile(mediaUrl);
            return buildMediaResponse(mediaFile, rangeHeader);
        } catch (SecurityException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/media/{filename}")
    public ResponseEntity<Resource> getMediaByFilename(
            @PathVariable String filename,
            @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader) {
        try {
            MediaFile mediaFile = resolveMediaFile(filename);
            return buildMediaResponse(mediaFile, rangeHeader);
        } catch (SecurityException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/my-entries")
    public ResponseEntity<Map<String, Object>> getMyEntries(@AuthenticationPrincipal Users user) {
        List<FarmingLogResponse> logs = farmingJournalService.getBySellerId(user.getId());
        return ResponseEntity.ok(Map.of("success", true, "data", logs));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteEntry(
            @AuthenticationPrincipal Users user,
            @PathVariable String id) {
        farmingJournalService.deleteEntry(id, user.getId());
        return ResponseEntity.ok(Map.of("success", true, "data", Map.of("message", "Entry deleted")));
    }

    private ResponseEntity<Resource> buildMediaResponse(MediaFile mediaFile, String rangeHeader) throws IOException {
        byte[] content = Files.readAllBytes(mediaFile.path());
        long totalLength = content.length;

        MediaType mediaType;
        try {
            mediaType = MediaType.parseMediaType(mediaFile.contentType());
        } catch (Exception ignored) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + mediaFile.fileName() + "\"");
        headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");

        if (rangeHeader == null || !rangeHeader.startsWith("bytes=")) {
            headers.setContentLength(totalLength);
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(mediaType)
                    .body(new ByteArrayResource(content));
        }

        long[] range = parseRange(rangeHeader, totalLength);
        if (range == null) {
            headers.set(HttpHeaders.CONTENT_RANGE, "bytes */" + totalLength);
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .headers(headers)
                    .contentType(mediaType)
                    .build();
        }

        int start = (int) range[0];
        int end = (int) range[1];
        byte[] partial = Arrays.copyOfRange(content, start, end + 1);

        headers.set(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + totalLength);
        headers.setContentLength(partial.length);

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .headers(headers)
                .contentType(mediaType)
                .body(new ByteArrayResource(partial));
    }

    private long[] parseRange(String rangeHeader, long totalLength) {
        try {
            String spec = rangeHeader.substring("bytes=".length()).trim();
            if (spec.contains(",")) {
                spec = spec.split(",")[0].trim();
            }

            String[] parts = spec.split("-", 2);
            String startPart = parts.length > 0 ? parts[0].trim() : "";
            String endPart = parts.length > 1 ? parts[1].trim() : "";

            long start;
            long end;

            if (startPart.isEmpty()) {
                long suffixLength = Long.parseLong(endPart);
                if (suffixLength <= 0) {
                    return null;
                }
                start = Math.max(0, totalLength - suffixLength);
                end = totalLength - 1;
            } else {
                start = Long.parseLong(startPart);
                end = endPart.isEmpty() ? totalLength - 1 : Long.parseLong(endPart);
            }

            if (start < 0 || end < start || start >= totalLength) {
                return null;
            }

            end = Math.min(end, totalLength - 1);
            return new long[]{start, end};
        } catch (Exception ignored) {
            return null;
        }
    }

    private String resolveSafeExtension(String originalFilename, String contentType) {
        if (originalFilename != null && !originalFilename.isBlank()) {
            String trimmed = originalFilename.trim();
            if (trimmed.contains("..") || trimmed.contains("/") || trimmed.contains("\\") || trimmed.indexOf('\0') >= 0) {
                return null;
            }
            int dotIndex = trimmed.lastIndexOf('.');
            if (dotIndex >= 0 && dotIndex < trimmed.length() - 1) {
                String ext = trimmed.substring(dotIndex).toLowerCase(Locale.ROOT);
                return switch (ext) {
                    case EXT_JPG -> EXT_JPG;
                    case EXT_JPEG -> EXT_JPEG;
                    case EXT_PNG -> EXT_PNG;
                    case EXT_GIF -> EXT_GIF;
                    case EXT_WEBP -> EXT_WEBP;
                    case EXT_MP4 -> EXT_MP4;
                    case EXT_WEBM -> EXT_WEBM;
                    case EXT_MOV -> EXT_MOV;
                    default -> null;
                };
            }
        }
        if (contentType != null) {
            return CONTENT_TYPE_EXTENSIONS.get(contentType.toLowerCase(Locale.ROOT));
        }
        return null;
    }

    private MediaFile resolveMediaFile(String rawMediaUrl) {
        if (rawMediaUrl == null || rawMediaUrl.isBlank()) {
            throw new IllegalArgumentException("Thiếu URL media");
        }

        String mediaUrl = rawMediaUrl.trim();
        if (mediaUrl.startsWith("/api/farming-journal/media")) {
            int urlIndex = mediaUrl.indexOf("url=");
            mediaUrl = urlIndex >= 0 ? mediaUrl.substring(urlIndex + 4) : "";
        }

        String filename = mediaUrl;
        if (mediaUrl.startsWith("/uploads/farming/")) {
            filename = mediaUrl.substring("/uploads/farming/".length());
        } else if (mediaUrl.startsWith("uploads/farming/")) {
            filename = mediaUrl.substring("uploads/farming/".length());
        }

        if (filename.isBlank()
                || filename.contains("..")
                || filename.contains("/")
                || filename.contains("\\")
                || !SAFE_FILENAME_PATTERN.matcher(filename).matches()) {
            throw new SecurityException("Tên tệp media không hợp lệ");
        }

        Path uploadDir = UPLOAD_DIR;
        Path resolved = uploadDir.resolve(filename).normalize();
        if (!resolved.startsWith(uploadDir)) {
            throw new SecurityException("Đường dẫn media không hợp lệ");
        }

        String contentType = detectContentType(resolved, filename);
        return new MediaFile(resolved, resolved.getFileName().toString(), contentType);
    }

    private String detectContentType(Path resolved, String filename) {
        try {
            String probed = Files.probeContentType(resolved);
            if (probed != null) {
                return probed;
            }
        } catch (IOException ignored) {
            // Fall back to extension-based content type
        }
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(EXT_MP4)) return "video/mp4";
        if (lower.endsWith(EXT_WEBM)) return "video/webm";
        if (lower.endsWith(EXT_MOV)) return "video/quicktime";
        if (lower.endsWith(EXT_PNG)) return "image/png";
        return "image/jpeg";
    }

    private record MediaFile(Path path, String fileName, String contentType) {}
}
