package ImageEX.ImageModel.Model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Document(collection = "images")
@Getter
@Setter
@ToString
public class Image {

    @Id
    private String id;
    private String name;
    private String originalUrl;
    private String processedUrl;
    private String filterType;
    private int width;
    private int height;
    private long size;
    private String format;
    private List<String> allUrls;
    private String processingMode;
}
