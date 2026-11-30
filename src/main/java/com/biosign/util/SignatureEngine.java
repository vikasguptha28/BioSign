package com.biosign.util;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import com.biosign.dto.SignatureStyleDTO;

public class SignatureEngine {

    // Spring Boot static directory
    private static final String TEMP_DIR =
            "src/main/resources/static/signatures/temp/";

    private static final String SIGNATURE_DIR =
            "src/main/resources/static/signatures/";

    // Generate 5 signature preview images
    public static List<SignatureStyleDTO> generateSignatureStyles(
            String fullName) {

        List<SignatureStyleDTO> styles = new ArrayList<>();

        String[] fonts = {
                "GreatVibes-Regular.ttf",
                "AlexBrush-Regular.ttf",
                "Allura-Regular.ttf",
                "DancingScript-Regular.ttf",
                "Sacramento-Regular.ttf"
        };

        File directory = new File(TEMP_DIR);

        if (!directory.exists()) {
            directory.mkdirs();
        }
        String prefix = HashUtil.generateSHA256(fullName)
                .substring(0, 8);

        for (int i = 0; i < fonts.length; i++) {

            String styleId = "STYLE_" + (i + 1);
            String fileName = prefix + "_" + styleId + ".png";
            String filePath = TEMP_DIR +  fileName;

            createSignatureImage(fullName, fonts[i], filePath);

            // Return web path
            styles.add(new SignatureStyleDTO(
                    styleId,
                    "/signatures/temp/" + fileName
            ));
        }

        return styles;
    }

    // Save selected preview image as permanent signature
    public static String generateSignatureImage(
            String signatureId,
            String previewImagePath) {

        try {

            File source = new File(
            		 "src/main/resources/static" + previewImagePath);

            if (!source.exists()) {
                throw new RuntimeException(
                        "Selected signature style not found: "
                                + source.getAbsolutePath());
            }

            File destinationDir = new File(SIGNATURE_DIR);

            if (!destinationDir.exists()) {
                destinationDir.mkdirs();
            }

            File destination = new File(
                    destinationDir,
                    signatureId + ".png");

            Files.copy(
                    source.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            // Return web path
            return "/signatures/" + signatureId + ".png";

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to save selected signature", e);
        }
    }

    // Internal image creation
    private static void createSignatureImage(
            String name,
            String fontFile,
            String filePath) {

        try {

            int width = 650;
            int height = 180;

            BufferedImage image = new BufferedImage(
                    width,
                    height,
                    BufferedImage.TYPE_INT_ARGB);

            Graphics2D g = image.createGraphics();

            // Transparent background
            g.setComposite(AlphaComposite.Clear);
            g.fillRect(0, 0, width, height);

            g.setComposite(AlphaComposite.SrcOver);

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Font font;

            InputStream is = SignatureEngine.class
                    .getResourceAsStream("/fonts/" + fontFile);

            if (is != null) {

                font = Font.createFont(
                        Font.TRUETYPE_FONT,
                        is).deriveFont(72f);

            } else {

                font = new Font(
                        "Serif",
                        Font.ITALIC,
                        72);
            }

            g.setFont(font);

            g.setColor(new Color(20, 20, 20));

            // Slight signature angle
            g.rotate(Math.toRadians(-5), 50, 80);

            g.drawString(name, 40, 110);

            // Decorative underline
            g.setStroke(new BasicStroke(2.0f));
            g.drawArc(330, 90, 240, 70, 0, -180);

            g.dispose();

            ImageIO.write(image, "png", new File(filePath));

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to generate signature image", e);
        }
    }
}