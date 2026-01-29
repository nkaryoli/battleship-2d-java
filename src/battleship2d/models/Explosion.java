package battleship2d.models;

import battleship2d.BattleShip2D;
import processing.core.PImage;
import processing.sound.SoundFile;

public class Explosion {
   // Mis variables de la animación

   private PImage[][] sprites;
   private int currentFrame = 0, frameCounter = 0, frameDelay = 2, fase = 0;
   private int x, y, targetRow, targetCol;
   private boolean finished = false, exploded = false, isHit;

   // El tiempo de espera para que la bomba "caiga"
   private int startTime;
   private final int delay = 2000; // Son 2 segundos de audio antes de la explosión visual

   // Cosas que necesito que me pasen desde la clase principal
   private final SoundFile bombDrop, bombExp;
   private final BattleShip2D parent;

   public Explosion(BattleShip2D parent, int x, int y, PImage sheet, int row, int col, boolean isHit, SoundFile drop, SoundFile exp) {
      this.parent = parent;
      this.x = x;
      this.y = y;
      this.targetRow = row;
      this.targetCol = col;
      this.isHit = isHit;
      this.bombDrop = drop;
      this.bombExp = exp;
      this.startTime = parent.millis(); // Guardo el tiempo exacto en el que hice click

//      loadSprites(sheet);
      this.sprites = parent.explosionSprites;

      if (!bombDrop.isPlaying() && parent.soundOn) {
         this.bombDrop.play(); // Que empiece a sonar el silbido de la bomba al nacer
      }
   }

   // Aquí corto la imagen bombSprite.png en pedacitos
//   private void loadSprites(PImage sheet) {
//      int filas = 3, cols = 7;
//      int w = sheet.width / cols;
//      int h = sheet.height / filas;
//      sprites = new PImage[filas][cols];
//      for (int f = 0; f < filas; f++) {
//         for (int c = 0; c < cols; c++) {
//            sprites[f][c] = sheet.get(c * w, f * h, w, h);
//         }
//      }
//   }
   public void update() {
      if (finished) {
         return;
      }

      // Si no han pasado los 2 segundos del audio de caída, no hago nada todavía
      if (parent.millis() - startTime < delay) {
         return;
      }

      // ¡BOOM! Pasaron los 2 segundos: suena el estallido y empiezo a animar
      if (!exploded) {
         if (!bombExp.isPlaying()) {
            bombExp.play();
         }

         exploded = true;
      }

      // Control de velocidad: no quiero que los frames pasen volando
      frameCounter++;
      if (frameCounter >= frameDelay) {
         currentFrame++;
         frameCounter = 0;

         // Si termino una fila del sprite, paso a la siguiente fase (humo, luego fuego)
         if (currentFrame >= sprites[fase].length) {
            currentFrame = 0;
            fase++;

            // Si ya recorrí las 3 fases, la explosión terminó
            if (fase > 2) {
               finished = true;

               // IMPORTANTE: Avisar al tablero que ya puede mostrar la X o la O
               parent.gameBoard.setVisible(targetRow, targetCol);

               // Actualizar el mensaje de impacto/fallo en la UI
               parent.updateMessage("RESULT", isHit);

               // 📌 Lógica de victoria: si ya llegamos a 4 hits, avisamos que el barco debe aparecer
               if (parent.hits == 4) {
                  parent.showSunkenShip = true;
                  parent.sinkingTimer = parent.millis(); // Iniciamos el timer para los frames del barco
               }
            }
         }
      }
   }

   public void display() {
      // Solo dibujo si ya "explotó" visualmente y la animación sigue activa
      if (exploded && !finished) {
         // Uso el tileSize del padre para que todo cuadre con la rejilla
         parent.image(sprites[fase][currentFrame], x, y, parent.TILESIZE, parent.TILESIZE);
      }
   }

   public boolean isFinished() {
      return finished;
   }
}
