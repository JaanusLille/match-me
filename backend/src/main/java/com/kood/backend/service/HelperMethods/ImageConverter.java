package com.kood.backend.service.HelperMethods;

import java.io.File;
import java.io.IOException;

import net.coobird.thumbnailator.Thumbnails;

// This can both compress and convert image dimensions (resize) and its result will be saved locally
// This can also force change aspect ratio as well as filetype if need be and even add watermarks
public class ImageConverter {
    public File processImage(File incomingImage) {
        File input = new File("input_image.jpg");
        File output = new File("output.jpg");

        try {
            Thumbnails.of(input)
                    .scale(1)
                    .outputQuality(0.5)
                    .toFile(output);// This is the thing that actually creates the image in the output path
        } catch (IOException e) {
            e.printStackTrace();
        }
        return output;
    }

}
