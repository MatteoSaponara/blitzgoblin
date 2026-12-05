package Screens;

import Engine.Config;
import Engine.GraphicsHandler;
import Engine.ImageLoader;
import GameObject.Sprite;

public final class TitleScreenBackground {
    private final Sprite image;

    public TitleScreenBackground() {
        image = new Sprite(ImageLoader.load("titlescreen.png"));
        image.setScale(Config.PIXEL_SCALE);
    }

    public void draw(GraphicsHandler graphicsHandler) {
        graphicsHandler.drawImage(
                image.getImage(),
                Math.round(image.getX()),
                Math.round(image.getY()),
                image.getWidth(),
                image.getHeight());
    }
}
