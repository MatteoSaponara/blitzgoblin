package Engine;

import GameObject.ImageEffect;

import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.IntStream;


/*
 * Sprites and tiles are drawn to an internal pixel grid (1 art pixel = 1 buffer pixel), which is flushed to the
 * window with a coverage-weighted upscale before any other draw call and at the end of the frame.
 */
public class GraphicsHandler {
    private static final AlphaComposite[] PARTICLE_ALPHA_COMPOSITES = createParticleAlphaComposites();
    private static final int TILE_SHADE_STEP = 52;
    //private static final int MAX_TILE_SHADE = 156;
    private static final int MAX_TILE_SHADE = 208;
    private static final float SHADOW_HUE = 0.62f;
    private static final float MAX_SHADOW_HUE_SHIFT = 0.08f;
    private static final float MAX_SHADOW_SATURATION_BOOST = 0.18f;

    private final Map<BufferedImage, BufferedImage[]> darkenedImageCache = new WeakHashMap<>();
    public boolean isDarkenedImageCacheEmpty() {
        return darkenedImageCache.isEmpty();
    }   
    private Graphics2D g;

    // device pixels per logical pixel (above 1 on scaled/HiDPI displays)
    private static double deviceScaleX = 1, deviceScaleY = 1;

    private BufferedImage pixelBuffer;
    private Graphics2D pixelGraphics;
    private int[] pixelData;
    private boolean pixelLayerDirty = false;
    private boolean pixelGridEnabled = true;

    // output at device resolution, built from the pixel grid
    private BufferedImage outBuffer;
    private int[] outData;
    private int[] hData;
    private int[] xI0, xI1, xW, yI0, yI1, yW;

    // when disabled (map editor), sprites are drawn straight to the window at world size
    public boolean isPixelGridEnabled() {
        return pixelGridEnabled;
    }

    public void setPixelGridEnabled(boolean pixelGridEnabled) {
        this.pixelGridEnabled = pixelGridEnabled;
    }

    // world units -> pixel grid
    public static int toPixelGrid(float worldValue) {
        return Math.round(worldValue / Config.PIXEL_SCALE);
    }

    public Graphics2D getGraphics() {
        flushPixelLayer();
        return g;
    }

    public void setGraphics(Graphics2D g) {
        this.g = g;
        this.pixelLayerDirty = false;
        AffineTransform t = g.getTransform();
        deviceScaleX = Math.max(1, Math.hypot(t.getScaleX(), t.getShearY()));
        deviceScaleY = Math.max(1, Math.hypot(t.getScaleY(), t.getShearX()));
    }

    public void setAlpha(float alpha) {
        flushPixelLayer();
        AlphaComposite composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha);
        if (g != null) {
            g.setComposite(composite);
        }
        if (pixelGraphics != null) {
            pixelGraphics.setComposite(composite);
        }
    }

    private void ensurePixelBuffer() {
        int outW = (int) Math.round(ScreenManager.getScreenWidth() * deviceScaleX);
        int outH = (int) Math.round(ScreenManager.getScreenHeight() * deviceScaleY);
        float scaleX = (float) (Config.PIXEL_SCALE * deviceScaleX);
        float scaleY = (float) (Config.PIXEL_SCALE * deviceScaleY);
        int width = (int) Math.ceil(outW / scaleX) + 1;
        int height = (int) Math.ceil(outH / scaleY) + 1;
        if (pixelBuffer == null || pixelBuffer.getWidth() != width || pixelBuffer.getHeight() != height
                || outBuffer.getWidth() != outW || outBuffer.getHeight() != outH) {
            if (pixelGraphics != null) {
                pixelGraphics.dispose();
            }
            pixelBuffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB_PRE);
            pixelGraphics = pixelBuffer.createGraphics();
            pixelGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            pixelGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            pixelGraphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            pixelGraphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
            outBuffer = new BufferedImage(outW, outH, BufferedImage.TYPE_INT_ARGB_PRE);
            pixelData = ((DataBufferInt) pixelBuffer.getRaster().getDataBuffer()).getData();
            outData = ((DataBufferInt) outBuffer.getRaster().getDataBuffer()).getData();
            hData = new int[outW * height];
            xI0 = new int[outW]; xI1 = new int[outW]; xW = new int[outW];
            yI0 = new int[outH]; yI1 = new int[outH]; yW = new int[outH];
            buildCoverageTable(outW, width, scaleX, xI0, xI1, xW);
            buildCoverageTable(outH, height, scaleY, yI0, yI1, yW);
        }
    }

    private static void buildCoverageTable(int outputSize, int inputSize, float scale,
                                           int[] firstIndex, int[] secondIndex, int[] secondWeight) {
        for (int output = 0; output < outputSize; output++) {
            double start = output / (double) scale;
            double end = (output + 1) / (double) scale;
            int first = Math.min((int) start, inputSize - 1);
            int second = Math.min(first + 1, inputSize - 1);
            double secondCoverage = Math.max(0, end - Math.max(start, first + 1.0));

            firstIndex[output] = first;
            secondIndex[output] = second;
            secondWeight[output] = Math.min(256, (int) Math.round(secondCoverage * scale * 256));
        }
    }

    private static final boolean MULTI_CORE = Runtime.getRuntime().availableProcessors() > 1;

    private static IntStream rows(int count) {
        IntStream rows = IntStream.range(0, count);
        return MULTI_CORE ? rows.parallel() : rows;
    }

    private static int lerp(int first, int second, int weight) {
        if (weight == 0 || first == second) return first;
        int inverseWeight = 256 - weight;
        int rb = (((first & 0xFF00FF) * inverseWeight + (second & 0xFF00FF) * weight) >>> 8) & 0xFF00FF;
        int ag = (((first >>> 8) & 0xFF00FF) * inverseWeight + ((second >>> 8) & 0xFF00FF) * weight) & 0xFF00FF00;
        return rb | ag;
    }

    // draws to the pixel grid; destination is (x1, y1) to (x2, y2) in grid pixels
    public void drawPixelImage(BufferedImage image, int x1, int y1, int x2, int y2, ImageEffect imageEffect) {
        ensurePixelBuffer();
        int width = x2 - x1;
        int height = y2 - y1;
        if (width <= 0 || height <= 0) {
            return;
        }
        pixelLayerDirty = true;
        switch (imageEffect) {
            case FLIP_HORIZONTAL:
                pixelGraphics.drawImage(image, x2, y1, -width, height, null);
                break;
            case FLIP_VERTICAL:
                pixelGraphics.drawImage(image, x1, y2, width, -height, null);
                break;
            case FLIP_H_AND_V:
                pixelGraphics.drawImage(image, x2, y2, -width, -height, null);
                break;
            default:
                pixelGraphics.drawImage(image, x1, y1, width, height, null);
                break;
        }
    }

    public void drawPixelGridRectangle(float x, float y, float width, float height,
                                       Color fillColor, Color borderColor) {
        ensurePixelBuffer();
        int x1 = toPixelGrid(x);
        int y1 = toPixelGrid(y);
        int x2 = toPixelGrid(x + width);
        int y2 = toPixelGrid(y + height);
        int pixelWidth = Math.max(x2 - x1, 1);
        int pixelHeight = Math.max(y2 - y1, 1);

        pixelLayerDirty = true;
        if (fillColor != null) {
            pixelGraphics.setColor(fillColor);
            pixelGraphics.fillRect(x1, y1, pixelWidth, pixelHeight);
        }
        if (borderColor != null) {
            pixelGraphics.setColor(borderColor);
            pixelGraphics.drawRect(x1, y1, pixelWidth - 1, pixelHeight - 1);
        }
    }

    public BufferedImage getDarkenedImage(BufferedImage image, int darknessAlpha) {
        int shadeLevel = Math.min(Math.max((darknessAlpha + TILE_SHADE_STEP / 2) / TILE_SHADE_STEP, 0),
                MAX_TILE_SHADE / TILE_SHADE_STEP);
        if (shadeLevel == 0) {
            return image;
        }

        BufferedImage[] darkenedImages = darkenedImageCache.get(image);
        if (darkenedImages == null) {
            darkenedImages = new BufferedImage[MAX_TILE_SHADE / TILE_SHADE_STEP];
            darkenedImageCache.put(image, darkenedImages);
        }
        int shadeIndex = shadeLevel - 1;
        if (darkenedImages[shadeIndex] == null) {
            BufferedImage darkenedImage = new BufferedImage(
                    image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
            int alpha = shadeLevel * TILE_SHADE_STEP;
            float shadeAmount = Math.min(alpha / (float) MAX_TILE_SHADE, 1f);
            float brightness = (255 - alpha) / 255f;
            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int pixel = image.getRGB(x, y);
                    if ((pixel >>> 24) == 0) {
                        darkenedImage.setRGB(x, y, pixel);
                        continue;
                    }

                    float[] hsb = Color.RGBtoHSB(
                            (pixel >>> 16) & 0xFF, (pixel >>> 8) & 0xFF, pixel & 0xFF, null);
                    hsb[0] = shiftHueTowardShadow(hsb[0], shadeAmount);
                    hsb[1] = Math.min(hsb[1] + MAX_SHADOW_SATURATION_BOOST * shadeAmount, 1f);
                    hsb[2] *= brightness;
                    int shaded = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                    darkenedImage.setRGB(x, y, (pixel & 0xFF000000) | (shaded & 0x00FFFFFF));
                }
            }
            darkenedImages[shadeIndex] = darkenedImage;
        }
        return darkenedImages[shadeIndex];
    }

    private static float shiftHueTowardShadow(float hue, float shadeAmount) {
        float hueDifference = SHADOW_HUE - hue;
        if (hueDifference > 0.5f) {
            hueDifference -= 1f;
        } else if (hueDifference < -0.5f) {
            hueDifference += 1f;
        }
        float shiftedHue = hue + hueDifference * MAX_SHADOW_HUE_SHIFT * shadeAmount;
        return shiftedHue - (float) Math.floor(shiftedHue);
    }

    // draws the pixel grid to the window at device resolution and clears it
    public void flushPixelLayer() {
        if (!pixelLayerDirty || g == null) {
            return;
        }
        pixelLayerDirty = false;

        int srcW = pixelBuffer.getWidth();
        int srcH = pixelBuffer.getHeight();
        int outW = outBuffer.getWidth();
        int outH = outBuffer.getHeight();

        rows(srcH).forEach(y -> {
            int src = y * srcW;
            int dst = y * outW;
            for (int x = 0; x < outW; x++) {
                int first = pixelData[src + xI0[x]];
                hData[dst + x] = lerp(first, pixelData[src + xI1[x]], xW[x]);
            }
        });

        rows(outH).forEach(y -> {
            int firstRow = yI0[y] * outW;
            int secondRow = yI1[y] * outW;
            int dst = y * outW;
            int weight = yW[y];
            for (int x = 0; x < outW; x++) {
                outData[dst + x] = lerp(hData[firstRow + x], hData[secondRow + x], weight);
            }
        });

        // draw 1:1 in device pixels so the window system never rescales it
        Graphics2D device = (Graphics2D) g.create();
        AffineTransform t = g.getTransform();
        device.setTransform(new AffineTransform(1, 0, 0, 1, t.getTranslateX(), t.getTranslateY()));
        device.setComposite(AlphaComposite.SrcOver);
        device.drawImage(outBuffer, 0, 0, null);
        device.dispose();

        java.util.Arrays.fill(pixelData, 0);
    }

    public void drawImage(BufferedImage image, int x, int y) {
        flushPixelLayer();
        g.drawImage(image, x, y, null);
    }

    public void drawImage(BufferedImage image, int x, int y, int width, int height) {
        flushPixelLayer();
        g.drawImage(image, x, y, width, height, null);
    }

    public void drawImage(BufferedImage image, int x, int y, int width, int height, ImageEffect imageEffect) {
        flushPixelLayer();
        switch (imageEffect) {
            case NONE:
                drawImage(image, x, y, width, height);
                break;
            case FLIP_HORIZONTAL:
                g.drawImage(image, x + width, y, -width, height, null);
                break;
            case FLIP_VERTICAL:
                g.drawImage(image, x, y + height, width, -height, null);
                break;
            case FLIP_H_AND_V:
                g.drawImage(image, x + width, y + height, -width, -height, null);
                break;
        }
    }

    

    public void drawRectangle(int x, int y, int width, int height, Color color) {
        flushPixelLayer();
        Color oldColor = g.getColor();

        g.setColor(color);
        g.drawRect(x, y, width, height);

        g.setColor(oldColor);
    }

    public void drawRectangle(int x, int y, int width, int height, Color color, int borderThickness) {
        flushPixelLayer();
        Stroke oldStroke = g.getStroke();
        Color oldColor = g.getColor();

        g.setStroke(new BasicStroke(borderThickness));
        g.setColor(color);
        g.drawRect(x, y, width, height);

        g.setStroke(oldStroke);
        g.setColor(oldColor);
    }

    public void drawFilledRectangle(int x, int y, int width, int height, Color color) {
        flushPixelLayer();
        Color oldColor = g.getColor();

        g.setColor(color);
        g.fillRect(x, y, width, height);

        g.setColor(oldColor);
    }

    public void drawParticle(float x, float y, float width, float height, float rotationDegrees,
                             Color color, boolean circular) {
        drawParticle(x, y, width, height, rotationDegrees, color, circular, 1);
    }

    public void drawParticle(float x, float y, float width, float height, float rotationDegrees,
                             Color color, boolean circular, float opacity) {
        if (pixelGridEnabled) {
            ensurePixelBuffer();
            AlphaComposite composite = getParticleAlphaComposite(opacity, pixelGraphics.getComposite());
            Color renderColor = composite == null && opacity < 1 ? applyOpacity(color, opacity) : color;
            int pixelX = toPixelGrid(x);
            int pixelY = toPixelGrid(y);
            int pixelWidth = Math.max(toPixelGrid(x + width) - pixelX, 1);
            int pixelHeight = Math.max(toPixelGrid(y + height) - pixelY, 1);
            if (rotationDegrees == 0) {
                Color oldColor = pixelGraphics.getColor();
                Composite oldComposite = pixelGraphics.getComposite();
                if (composite != null) {
                    pixelGraphics.setComposite(composite);
                }
                pixelGraphics.setColor(renderColor);
                if (circular) {
                    pixelGraphics.fillOval(pixelX, pixelY, pixelWidth, pixelHeight);
                } else {
                    pixelGraphics.fillRect(pixelX, pixelY, pixelWidth, pixelHeight);
                }
                pixelGraphics.setColor(oldColor);
                if (composite != null) {
                    pixelGraphics.setComposite(oldComposite);
                }
                pixelLayerDirty = true;
                return;
            }

            Graphics2D particleGraphics = (Graphics2D) pixelGraphics.create();
            particleGraphics.rotate(Math.toRadians(rotationDegrees),
                    pixelX + pixelWidth / 2.0, pixelY + pixelHeight / 2.0);
            if (composite != null) {
                particleGraphics.setComposite(composite);
            }
            particleGraphics.setColor(renderColor);
            if (circular) {
                particleGraphics.fill(new Ellipse2D.Float(pixelX, pixelY, pixelWidth, pixelHeight));
            } else {
                particleGraphics.fill(new Rectangle2D.Float(pixelX, pixelY, pixelWidth, pixelHeight));
            }
            particleGraphics.dispose();
            pixelLayerDirty = true;
            return;
        }

        flushPixelLayer();
        AlphaComposite composite = getParticleAlphaComposite(opacity, g.getComposite());
        Color renderColor = composite == null && opacity < 1 ? applyOpacity(color, opacity) : color;
        Graphics2D particleGraphics = (Graphics2D) g.create();
        particleGraphics.rotate(Math.toRadians(rotationDegrees), x + width / 2.0, y + height / 2.0);
        if (composite != null) {
            particleGraphics.setComposite(composite);
        }
        particleGraphics.setColor(renderColor);
        if (circular) {
            particleGraphics.fill(new Ellipse2D.Float(x, y, width, height));
        } else {
            particleGraphics.fill(new Rectangle2D.Float(x, y, width, height));
        }
        particleGraphics.dispose();
    }

    private static AlphaComposite getParticleAlphaComposite(float opacity, Composite currentComposite) {
        if (opacity >= 1 || !(currentComposite instanceof AlphaComposite)) {
            return null;
        }
        AlphaComposite alphaComposite = (AlphaComposite) currentComposite;
        if (alphaComposite.getRule() != AlphaComposite.SRC_OVER || alphaComposite.getAlpha() != 1) {
            return null;
        }
        return PARTICLE_ALPHA_COMPOSITES[Math.max(0, Math.min(255, Math.round(opacity * 255)))];
    }

    private static Color applyOpacity(Color color, float opacity) {
        int colorAlpha = Math.round(color.getAlpha() * opacity);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), colorAlpha);
    }

    private static AlphaComposite[] createParticleAlphaComposites() {
        AlphaComposite[] composites = new AlphaComposite[256];
        for (int alpha = 0; alpha < composites.length; alpha++) {
            composites[alpha] = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha / 255f);
        }
        return composites;
    }

    public void drawParticleImage(BufferedImage image, float x, float y, float width, float height,
                                  float rotationDegrees, float alpha) {
        if (pixelGridEnabled) {
            ensurePixelBuffer();
            int pixelX = toPixelGrid(x);
            int pixelY = toPixelGrid(y);
            int pixelWidth = Math.max(toPixelGrid(width), 1);
            int pixelHeight = Math.max(toPixelGrid(height), 1);
            Graphics2D particleGraphics = (Graphics2D) pixelGraphics.create();
            particleGraphics.rotate(Math.toRadians(rotationDegrees),
                    pixelX + pixelWidth / 2.0, pixelY + pixelHeight / 2.0);
            if (alpha < 1) {
                particleGraphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            }
            particleGraphics.drawImage(image, pixelX, pixelY, pixelWidth, pixelHeight, null);
            particleGraphics.dispose();
            pixelLayerDirty = true;
            return;
        }

        flushPixelLayer();
        Graphics2D particleGraphics = (Graphics2D) g.create();
        particleGraphics.rotate(Math.toRadians(rotationDegrees), x + width / 2.0, y + height / 2.0);
        if (alpha < 1) {
            particleGraphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }
        particleGraphics.drawImage(image, Math.round(x), Math.round(y),
                Math.round(width), Math.round(height), null);
        particleGraphics.dispose();
    }

    public void drawFilledRectangleWithBorder(int x, int y, int width, int height, Color fillColor, Color borderColor, int borderThickness) {
        drawFilledRectangle(x, y, width, height, fillColor);
        drawRectangle(x, y, width, height, borderColor, borderThickness);
    }

    public void drawString(String text, int x, int y, Font font, Color color) {
        drawString(text, x, y, font, color, 0);
    }

    public void drawString(String text, int x, int y, Font font, Color color, float rotationDegrees) {
        if (!pixelGridEnabled) {
            drawStringDirect(text, x, y, font, color, rotationDegrees);
            return;
        }

        ensurePixelBuffer();
        Font oldFont = pixelGraphics.getFont();
        Color oldColor = pixelGraphics.getColor();
        RenderingHints oldHints = pixelGraphics.getRenderingHints();
        AffineTransform oldTransform = pixelGraphics.getTransform();

        pixelGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        pixelGraphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        pixelGraphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        pixelGraphics.setFont(toPixelFont(font));
        pixelGraphics.setColor(color);
        int pixelX = toPixelGrid(x);
        int pixelY = toPixelGrid(y);
        if (rotationDegrees != 0) {
            FontMetrics metrics = pixelGraphics.getFontMetrics();
            pixelGraphics.rotate(Math.toRadians(rotationDegrees),
                    pixelX + metrics.stringWidth(text) / 2.0,
                    pixelY + (metrics.getDescent() - metrics.getAscent()) / 2.0);
        }
        pixelGraphics.drawString(text, pixelX, pixelY);

        pixelGraphics.setTransform(oldTransform);
        pixelGraphics.setFont(oldFont);
        pixelGraphics.setColor(oldColor);
        pixelGraphics.setRenderingHints(oldHints);
        pixelLayerDirty = true;
    }

    private void drawStringDirect(String text, int x, int y, Font font, Color color, float rotationDegrees) {
        flushPixelLayer();
        Font oldFont = g.getFont();
        Color oldColor = g.getColor();
        AffineTransform oldTransform = rotationDegrees == 0 ? null : g.getTransform();

        g.setFont(font);
        g.setColor(color);
        if (rotationDegrees != 0) {
            FontMetrics metrics = g.getFontMetrics();
            g.rotate(Math.toRadians(rotationDegrees),
                    x + metrics.stringWidth(text) / 2.0,
                    y + (metrics.getDescent() - metrics.getAscent()) / 2.0);
        }
        g.drawString(text, x, y);

        if (oldTransform != null) {
            g.setTransform(oldTransform);
        }
        g.setFont(oldFont);
        g.setColor(oldColor);
    }

    private static Font toPixelFont(Font font) {
        return font.deriveFont(font.getSize2D() / Config.PIXEL_SCALE);
    }

    public static double[] getDeviceScale (){
        return new double[]{deviceScaleX, deviceScaleY};
    }

    // https://stackoverflow.com/a/35222059 and https://stackoverflow.com/a/31831120
    public void drawStringWithOutline(String text, int x, int y, Font font, Color textColor, Color outlineColor, float outlineThickness) {
        if (!pixelGridEnabled) {
            drawStringWithOutlineDirect(text, x, y, font, textColor, outlineColor, outlineThickness);
            return;
        }

        ensurePixelBuffer();
        Color originalColor = pixelGraphics.getColor();
        Stroke originalStroke = pixelGraphics.getStroke();
        Font originalFont = pixelGraphics.getFont();
        RenderingHints originalHints = pixelGraphics.getRenderingHints();
        pixelGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        pixelGraphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        pixelGraphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
        Font pixelFont = toPixelFont(font);
        pixelGraphics.setFont(pixelFont);

        GlyphVector glyphVector = pixelFont.createGlyphVector(pixelGraphics.getFontRenderContext(), text);
        Shape textShape = glyphVector.getOutline();
        AffineTransform at = new AffineTransform();
        at.setToTranslation(toPixelGrid(x), toPixelGrid(y));
        textShape = at.createTransformedShape(textShape);

        if (outlineThickness > 0) {
            float pixelOutlineThickness = Math.max(1,
                    Math.round(outlineThickness / Config.PIXEL_SCALE));
            pixelGraphics.setStroke(new BasicStroke(pixelOutlineThickness,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            pixelGraphics.setColor(outlineColor);
            pixelGraphics.draw(textShape);
        }
        pixelGraphics.setColor(textColor);
        pixelGraphics.fill(textShape);

        pixelGraphics.setColor(originalColor);
        pixelGraphics.setStroke(originalStroke);
        pixelGraphics.setFont(originalFont);
        pixelGraphics.setRenderingHints(originalHints);
        pixelLayerDirty = true;
    }

    private void drawStringWithOutlineDirect(String text, int x, int y, Font font,
                                             Color textColor, Color outlineColor, float outlineThickness) {
        flushPixelLayer();
        Color originalColor = g.getColor();
        Stroke originalStroke = g.getStroke();
        Font originalFont = g.getFont();
        g.setFont(font);

        GlyphVector glyphVector = font.createGlyphVector(g.getFontRenderContext(), text);
        Shape textShape = glyphVector.getOutline(x, y);
        if (outlineThickness > 0) {
            g.setStroke(new BasicStroke(outlineThickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(outlineColor);
            g.draw(textShape);
        }
        g.setColor(textColor);
        g.fill(textShape);

        g.setColor(originalColor);
        g.setStroke(originalStroke);
        g.setFont(originalFont);
    }
}