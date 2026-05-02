package ImageEX.ImageModel.dto;



import java.util.List;
public class ImageResponse {

    private List<String> urls;
    private String filters;
    private String mode;

    public ImageResponse(List<String> urls, String filters, String mode) {
        this.urls = urls;
        this.filters = filters;
        this.mode = mode;
    }

    public List<String> getUrls() {
        return urls;
    }

    public String getFilters() {
        return filters;
    }

    public String getMode() {
        return mode;
    }
}
