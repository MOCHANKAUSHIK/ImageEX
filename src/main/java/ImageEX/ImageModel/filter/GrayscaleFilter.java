package ImageEX.ImageModel.filter;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import org.springframework.stereotype.Component;
@Component
public class GrayscaleFilter implements ImageFilter {

    @Override
    public String getName() {
        return "grayscale";
    }

    @Override
    public BufferedImage apply(BufferedImage image) {
        BufferedImage result = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_BYTE_GRAY
        );

        Graphics g = result.getGraphics();
        g.drawImage(image, 0, 0, null);
        g.dispose();

        return result;
    }
}