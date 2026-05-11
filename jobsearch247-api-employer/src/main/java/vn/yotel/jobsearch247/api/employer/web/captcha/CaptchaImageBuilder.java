package vn.yotel.jobsearch247.api.employer.web.captcha;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;

@Slf4j
@Service
public class CaptchaImageBuilder {
    public String build(BasicFile basicFile) {
        String fileNameWithoutExtension = basicFile.getFileNameWithoutExtension();
        String folderPath = basicFile.getFolderPath();
        if (fileNameWithoutExtension == null || fileNameWithoutExtension.length() == 0) {
            log.error("fileNameWithoutExtension must not empty!");
            return null;
        }
        if (folderPath == null || folderPath.length() == 0) {
            log.error("folderPath must not empty!");
            return null;
        }
        try {
            Color bgColor = new Color(240, 240, 240);
            String format = "jpg";
            Color textColor = Color.DARK_GRAY;
            Color circleColor = new Color(190, 160, 150);
            Font textFont = new Font("Verdana", Font.BOLD, 19);
            int charsToPrint = 4;
            int width = 120;
            int height = 30;
            int circlesToDraw = 10;
            float horizMargin = 20.0f;
            double rotationRange = 0;
            BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = (Graphics2D) bufferedImage.getGraphics();
            g.setColor(bgColor);
            g.fillRect(0, 0, width, height);

            // lets make some noisey circles
            g.setColor(circleColor);
            for (int i = 0; i < circlesToDraw; i++) {
                int L = (int) (Math.random() * height / 2.0);
                int X = (int) (Math.random() * width - L);
                int Y = (int) (Math.random() * height - L);
                g.draw3DRect(X, Y, L * 2, L * 2, true);
            }
            g.setColor(textColor);
            g.setFont(textFont);
            FontMetrics fontMetrics = g.getFontMetrics();
            int maxAdvance = fontMetrics.getMaxAdvance();
            int fontHeight = fontMetrics.getHeight();

            // i removed 1 and l and i because there are confusing to users...
            // Z, z, and N also get confusing when rotated
            // this should ideally be done for every language...
            // 0, O and o removed because there are confusing to users...
            // i like controlling the characters though because it helps prevent confusion
            String elegibleChars = "0123456789";
            char[] chars = elegibleChars.toCharArray();
            float spaceForLetters = -horizMargin * 2 + width;
            float spacePerChar = spaceForLetters / (charsToPrint - 1.0f);
            StringBuffer finalString = new StringBuffer();
            for (int i = 0; i < charsToPrint; i++) {
                double randomValue = Math.random();
                int randomIndex = (int) Math.round(randomValue * (chars.length - 1));
                char characterToShow = chars[randomIndex];
                finalString.append(characterToShow);

                // this is a separate canvas used for the character so that
                // we can rotate it independently
                int charWidth = fontMetrics.charWidth(characterToShow);
                int charDim = Math.max(maxAdvance, fontHeight);
                int halfCharDim = (int) (charDim / 2);
                BufferedImage charImage = new BufferedImage(charDim, charDim, BufferedImage.TYPE_INT_ARGB);
                Graphics2D charGraphics = charImage.createGraphics();
                charGraphics.translate(halfCharDim, halfCharDim);
                double angle = (Math.random() - 0.5) * rotationRange;
                charGraphics.transform(AffineTransform.getRotateInstance(angle));
                charGraphics.translate(-halfCharDim, -halfCharDim);
                charGraphics.setColor(textColor);
                charGraphics.setFont(textFont);
                int charX = (int) (0.5 * charDim - 0.5 * charWidth);
                charGraphics.drawString("" + characterToShow, charX, (int) ((charDim - fontMetrics.getAscent()) / 2 + fontMetrics.getAscent()));
                float x = horizMargin + spacePerChar * (i) - charDim / 2.0f;
//                int y = (int) ((height - charDim)/2);
                int y = (int) ((height - charDim));
                g.drawImage(charImage, (int) x, y, charDim, charDim, null, null);
                charGraphics.dispose();
            }
            g.setColor(bgColor);
            g.drawRect(0, 0, width - 1, height - 1);
            g.dispose();
            String fileName = fileNameWithoutExtension + "." + format;
            String filePath = basicFile.getFolderPath() + "/" + fileName;
            File outputFile = new File(filePath);

            ImageIO.write(bufferedImage, format, outputFile);
            outputFile.setExecutable(true, false);
            outputFile.setWritable(true, true);
            outputFile.setReadable(true, false);
            basicFile.setFileName(fileName);
            basicFile.setFilePath(filePath);
            basicFile.setExtension(format);
            return finalString.toString();
        } catch (Exception ex) {
            log.error("", ex);
            return null;
        }
    }
}
