package ImageEX.ImageModel.filter;

import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

import org.springframework.stereotype.Component;

@Component
public class SharpenFilter implements ImageFilter {

    @Override
    public String getName() {
        return "sharpen";
    }

    @Override
    public BufferedImage apply(BufferedImage image) {

        float[] matrix = {
                0, -1, 0,
                -1, 5, -1,
                0, -1, 0
        };

        BufferedImageOp op = new ConvolveOp(
                new Kernel(3, 3, matrix)
        );

        return op.filter(image, null);
    }
}
