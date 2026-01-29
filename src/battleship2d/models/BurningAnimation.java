package battleship2d.models;

import battleship2d.BattleShip2D;
import processing.core.PImage;

public class BurningAnimation {

    private PImage[][] sprites; 
    private int currentFrame = 0;
    private int frameCounter = 0;
    private int frameDelay = 10; 
    private int fase = 0;         
    private int x, y;             
    private boolean finished = false;
    
    // Necesito la referencia a la clase principal para usar sus métodos de dibujo
    private final BattleShip2D parent;

    public BurningAnimation(BattleShip2D parent, int x, int y, PImage sheet) {
        this.parent = parent;
        this.x = x;
        this.y = y;
        loadSprites(sheet);
    }

    private void loadSprites(PImage sheet) {
        int filas = 3;   
        int cols = 4;    
        int w = sheet.width / cols;
        int h = sheet.height / filas;

        sprites = new PImage[filas][cols];
        

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                sprites[f][c] = sheet.get(c * w, f * h, w, h);
            }
        }
    }

    public void update() {
        if (finished) return;

        frameCounter++;
        if (frameCounter >= frameDelay) {
            currentFrame++;
            frameCounter = 0;

            if (currentFrame >= sprites[fase].length) {
                currentFrame = 0;
                fase++;
                if (fase >= sprites.length) {
                    finished = true; // Aquí marco que ya terminé de quemarme
                }
            }
        }
    }

    public void display() {
        if (!finished) {
            // Uso parent.tileSize porque está en la clase principal
            float scale = 0.8f; 

            int drawW = (int) (parent.TILESIZE * 2 * scale);
            int drawH = (int) (parent.TILESIZE * 2 * scale);

            int drawX = x + (parent.TILESIZE * 2 - drawW) / 2;
            int drawY = y + (parent.TILESIZE * 2 - drawH) / 2;

            // Dibujo usando la instancia de PApplet (parent)
            parent.image(sprites[fase][currentFrame], drawX, drawY, drawW, drawH);
        }
    }

    public boolean isFinished() {
        return finished;
    }
}