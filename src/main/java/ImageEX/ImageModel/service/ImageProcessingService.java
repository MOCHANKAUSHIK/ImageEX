package ImageEX.ImageModel.service;

import java.awt.image.BufferedImage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import  ImageEX.ImageModel.filter.ImageFilter;

import org.springframework.stereotype.Service;

@Service
public class ImageProcessingService {

    private final Map<String, ImageFilter> filterMap = new HashMap<>();

    public ImageProcessingService(List<ImageFilter> filters) {
        for (ImageFilter filter : filters) {
            filterMap.put(filter.getName().toLowerCase(), filter);
        }
    }

    public BufferedImage applyFilter(BufferedImage image, String filterName) {

        ImageFilter filter = filterMap.get(filterName.toLowerCase());

        if (filter == null) {
            throw new RuntimeException("Filter not found: " + filterName);
        }
       


        return filter.apply(image);
    }
}