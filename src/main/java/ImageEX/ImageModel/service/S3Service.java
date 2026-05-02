package ImageEX.ImageModel.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.core.sync.RequestBody;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;


import javax.imageio.ImageIO;
@Service
public class S3Service {

    @Value("${aws.bucketName}")
    private String bucketName;

    private final S3Client s3Client;

    
    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }
    public void deleteFile(String key) {
    s3Client.deleteObject(b -> b.bucket(bucketName).key(key));
    }

    public String uploadBufferedImage(BufferedImage image, String key) throws IOException {

        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", os);

        byte[] bytes = os.toByteArray();

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(key)
                        .build(),
                RequestBody.fromBytes(bytes)
        );

        return "https://" + bucketName + ".s3.amazonaws.com/" + key;
    }
}