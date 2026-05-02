package ImageEX.ImageModel.filter;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

import org.springframework.stereotype.Component;
@Component
public class BlurFilter implements ImageFilter {

    @Override
    public String getName() {
        return "blur";
    }

    @Override
    public BufferedImage apply(BufferedImage image) {

        float[] matrix = {
                1/9f, 1/9f, 1/9f,
                1/9f, 1/9f, 1/9f,
                1/9f, 1/9f, 1/9f
        };

        BufferedImageOp op = new ConvolveOp(
                new Kernel(3, 3, matrix)
        );

        return op.filter(image, null);
    }
}
