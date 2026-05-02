package ImageEX.ImageModel.filter;

import java.awt.image.BufferedImage;

public interface ImageFilter {
    String getName();
    BufferedImage apply(BufferedImage input);
}
