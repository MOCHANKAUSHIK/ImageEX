package ImageEX.ImageModel.service;

import org.springframework.stereotype.Service;

import ImageEX.ImageModel.Model.Image;
import ImageEX.ImageModel.Repository.ImageRepository;
import ImageEX.ImageModel.dto.ImageResponse;


import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;

import java.util.List;

import javax.imageio.ImageIO;
import ImageEX.ImageModel.Controller.ProcessingMode;


@Service
public class ImageService {

    private final ImageRepository repository;
    private final S3Service s3Service;
    private final ImageProcessingService processingService;
    

    public ImageService(ImageRepository repository,
                        S3Service s3Service,
                        ImageProcessingService processingService) {
        this.repository = repository;
        this.s3Service = s3Service;
        this.processingService = processingService;
        
    }

public ImageResponse processAndUpload(File file, String[] filters, ProcessingMode mode) throws Exception {

    System.out.println("\n=== IMAGE PROCESSING STARTED ===");
    System.out.println("File: " + file.getAbsolutePath());
    System.out.println("Filters: " + String.join(" -> ", filters));
    System.out.println("Mode: " + mode);

    BufferedImage original = ImageIO.read(file);

    if (original == null) {
        throw new RuntimeException("Invalid image file: " + file.getAbsolutePath());
    }

    System.out.println("Loaded image: " + original.getWidth() + "x" + original.getHeight());

    String baseName = file.getName().replaceAll("\\s+", "_");
    String folder = baseName + "_" + System.currentTimeMillis();

    List<String> urls = new ArrayList<>();

    // 🔹 Upload original
    String originalKey = folder + "/0_original.jpg";
    String originalUrl = s3Service.uploadBufferedImage(original, originalKey);

    System.out.println("\nUploading ORIGINAL...");
    System.out.println("S3 Key: " + originalKey);
    System.out.println("URL: " + originalUrl);

    urls.add(originalUrl);

    BufferedImage current = original;

    // 🔥 Core pipeline
    for (int i = 0; i < filters.length; i++) {

        String filter = filters[i].trim();

        System.out.println("\nApplying filter [" + (i + 1) + "/" + filters.length + "]: " + filter);

        if (mode == ProcessingMode.INDIVIDUAL) {
            System.out.println("Mode: INDIVIDUAL (applied on ORIGINAL)");
        } else {
            System.out.println("Mode: CHAIN (applied on previous output)");
        }

        long start = System.currentTimeMillis();

        BufferedImage output;

        if (mode == ProcessingMode.INDIVIDUAL) {
            output = processingService.applyFilter(original, filter);
        } else {
            current = processingService.applyFilter(current, filter);
            output = current;
        }

        String key = folder + "/" + (i + 1) + "_" + filter + ".jpg";
        String url = s3Service.uploadBufferedImage(output, key);

        long end = System.currentTimeMillis();

        System.out.println("Generated image for filter: " + filter);
        System.out.println("S3 Key: " + key);
        System.out.println("URL: " + url);
        System.out.println("Processing time: " + (end - start) + " ms");

        urls.add(url);
    }

    // 🔹 Save metadata
    Image img = new Image();
    img.setName(baseName);
    img.setFilterType(String.join(",", filters));
    img.setProcessingMode(mode.name());
    img.setAllUrls(urls);
    img.setWidth(original.getWidth());
    img.setHeight(original.getHeight());
    img.setSize(file.length());
    img.setFormat(getExtension(file.getName()));

    repository.save(img);

    System.out.println("\n=== PROCESS COMPLETE ===");
    System.out.println("Total outputs: " + urls.size());
    urls.forEach(u -> System.out.println("→ " + u));

    System.out.println("\nSaved metadata to MongoDB");
    System.out.println("Image Name: " + baseName);
    System.out.println("Mode: " + mode);

    return new ImageResponse(
    urls,
    String.join(",", filters),
    mode.name()
);
}

public void listImages() {

    List<Image> images = repository.findAll();

    if (images.isEmpty()) {
        System.out.println("No images found.");
        return;
    }

    System.out.println("---- Stored Images ----");

    for (Image img : images) {
        System.out.println(
            "ID: " + img.getId() +
            " | Name: " + img.getName() +
            " | Filters: " + img.getFilterType()
        );
    }
}

public void delete(String id) {

    Image img = repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Image not found: " + id));

    try {
        String originalKey = extractKeyFromUrl(img.getOriginalUrl());
        String processedKey = extractKeyFromUrl(img.getProcessedUrl());

        s3Service.deleteFile(originalKey);
        s3Service.deleteFile(processedKey);

        repository.deleteById(id);

        System.out.println("Deleted image with ID: " + id);

    } catch (Exception e) {
        System.out.println("Error deleting image: " + e.getMessage());
    }
}

private String extractKeyFromUrl(String url) {
    try {
        return url.split(".amazonaws.com/")[1];
    } catch (Exception e) {
        throw new RuntimeException("Invalid S3 URL: " + url);
    }
}
private String getExtension(String name) {
    return name.substring(name.lastIndexOf('.') + 1);
}
}

