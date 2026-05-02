package ImageEX.ImageModel.Controller;

import java.io.File;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import ImageEX.ImageModel.service.ImageService;


@RestController
@RequestMapping("/images")
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "filters", defaultValue = "grayscale") String filters,
            @RequestParam(value = "mode", defaultValue = "chain") String mode
    ) throws Exception {

        // convert inputs
        String[] filterArray = filters.split(",");
        ProcessingMode processingMode = ProcessingMode.from(mode);

        // temp file
        File tempFile = File.createTempFile("upload_", file.getOriginalFilename());
        file.transferTo(tempFile);

        // process
        var result = imageService.processAndUpload(tempFile, filterArray, processingMode);

        tempFile.delete();

        return ResponseEntity.ok(result);
    }
}