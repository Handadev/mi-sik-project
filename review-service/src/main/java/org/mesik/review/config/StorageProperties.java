package org.mesik.review.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "file.upload")
public class StorageProperties {

    private String basePath = "/data/uploads/reviews";
    private String maxSize = "5MB";
    private String allowedExtensions = "jpg,jpeg,png,webp";
    private int maxImagesPerReview = 5;

    private OriginalConfig original = new OriginalConfig();
    private ThumbnailConfig thumbnail = new ThumbnailConfig();

    @Getter
    @Setter
    public static class OriginalConfig {
        private int maxWidth = 1920;
        private int maxHeight = 1080;
    }

    @Getter
    @Setter
    public static class ThumbnailConfig {
        private int width = 400;
        private int height = 300;
    }

    public long getMaxSizeInBytes() {
        String size = maxSize.toUpperCase();
        if (size.endsWith("MB")) {
            return Long.parseLong(size.replace("MB", "").trim()) * 1024 * 1024;
        } else if (size.endsWith("KB")) {
            return Long.parseLong(size.replace("KB", "").trim()) * 1024;
        }
        return Long.parseLong(size);
    }

    public String[] getAllowedExtensionsArray() {
        return allowedExtensions.split(",");
    }
}
