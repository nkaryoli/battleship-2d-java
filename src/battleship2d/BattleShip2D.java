package battleship2d;

import java.util.ArrayList;
import processing.core.PApplet;
import processing.core.PFont;
import processing.core.PImage;
import processing.sound.*;
import view.DrawUI;
import battleship2d.models.Explosion;
import battleship2d.models.BurningAnimation;
import battleship2d.models.Board;

public class BattleShip2D extends PApplet {

   // Imágenes y sonidos globales
   public PImage imgSea, explotionSheet, imgBg, smokeSheet, bg, soundSheet, startBtn, startHovered, exitBtn, exitHovered, againBtn, againHovered;
   public SoundFile music, musicStart, standBy, bombDrop, bombExp;
   public PImage[][] explosionSprites;
   public PImage[][] soundSprites;

   // Ajustes del tablero
   public final int TILESIZE = 62;
   public final int ROWCOUNT = 9;
   private final int COLUMNCOUNT = 9;
   private final int BOARDWIDTH = COLUMNCOUNT * TILESIZE;
   private final int BOARDHEIGHT = ROWCOUNT * TILESIZE;

   final int BTN_SMALL_W = 160;
   final int BTN_SMALL_H = 40;

   final int BTN_LARGE_W = 300;
   final int BTN_LARGE_H = 78;

   // El objeto que maneja la lógica del mapa
   public Board gameBoard;

   // Control para que el barco no aparezca antes de la explosión
   public boolean showSunkenShip = false;

   // Settings
   public boolean soundOn = true;

   // UI y Mensajes
   String messageUI = "BIENVENIDO, COMANDANTE";
   int messageColor = 200;

   // Tiempos y estados
   int lastAttackTime = 0;
   int COOLDOWN = 3000; // 3 segundos entre disparos
   int timerMessage = 0;
   int victoryMoment = 0;
   int state = 0; // 0: Menu, 1: Juego, 2: Victoria
   public int hits = 0;

   // Animación del barco rompiéndose
   PImage[] boatFrames = new PImage[4];
   public int sinkingFrame = 0;
   public int sinkingTimer = 0;

   // Listas de animaciones activas
   ArrayList<Explosion> explosions = new ArrayList<>();
   ArrayList<BurningAnimation> burningAnimations = new ArrayList<>();

   public static void main(String[] args) {
      PApplet.main("battleship2d.BattleShip2D");
   }

   @Override
   public void settings() {
      size(BOARDWIDTH + 550, BOARDHEIGHT + 160);
   }

   @Override
   public void setup() {
      frameRate(30);

      // Cargo mis imágenes y las preparo
      bg = loadImage("bg.png");
      bg.resize(BOARDWIDTH + 550, BOARDHEIGHT + 100);
      imgSea = loadImage("sea.png");
      imgSea.resize(TILESIZE, TILESIZE);
      imgBg = loadImage("imgBg1.png");
      imgBg.resize(BOARDWIDTH + 550, BOARDHEIGHT + 160);
      explotionSheet = loadImage("bombSprite.png");
      smokeSheet = loadImage("smokeSprite.png");
      soundSheet = loadImage("soundSprite.png");
      startBtn = loadImage("startBtn2.png");
      startHovered = loadImage("startBtnHover.png");
      exitBtn = loadImage("exitBtn.png");
      exitHovered = loadImage("exitBtnHover.png");
      againBtn = loadImage("againBtn.png");
      againHovered = loadImage("againHover.png");
      soundSprites = new PImage[1][2];

      int sw = soundSheet.width / 2;
      int sh = soundSheet.height;

      for (int c = 0; c < 2; c++) {
         soundSprites[0][c] = soundSheet.get(c * sw, 0, sw, sh);
      }

      explosionSprites = new PImage[3][7];

      int w = explotionSheet.width / 7;
      int h = explotionSheet.height / 3;

      for (int f = 0; f < 3; f++) {
         for (int c = 0; c < 7; c++) {
            explosionSprites[f][c] = explotionSheet.get(c * w, f * h, w, h);
         }
      }
      // Divido el sprite del barco en 4 cuadros para el hundimiento
      PImage boatSheet = loadImage("boatSprite.png");
      int fW = boatSheet.width / 4;
      int fH = boatSheet.height;

      for (int i = 0; i < 4; i++) {
         boatFrames[i] = boatSheet.get(i * fW, 0, fW, fH);
         boatFrames[i].resize(TILESIZE * 2, TILESIZE * 2);
      }

      PFont fuenteNegrita = createFont("Arial Bold", 25);
      textFont(fuenteNegrita);

      // Cargo mis audios
      musicStart = new SoundFile(this, "horn.mp3");
      music = new SoundFile(this, "music.wav");
      standBy = new SoundFile(this, "sirens.mp3");
      bombDrop = new SoundFile(this, "bombDrop.mp3");
      bombExp = new SoundFile(this, "explosion.mp3");

      musicStart.loop();
      applySoundSettings();

      // Inicializo mi tablero modular
      gameBoard = new Board(this, ROWCOUNT, COLUMNCOUNT);
   }

   @Override
   public void draw() {
      if (state == 0) {
         DrawUI.startMenu(this, imgBg, startBtn, startHovered, exitBtn, exitHovered);
      } else if (state == 1) {
         drawGame();
      } else if (state == 2) {
         drawResetMenu();
      }
   }

   void drawGame() {
//      background(25, 50, 100);
      image(bg, 0, 0);
      // 2. Empujamos todo el contenido del juego 100px
      pushMatrix();
      translate(275, 50);

      gameBoard.render();

      // 1. DIBUJAR BARCO SI HITS == 4 (Lógica de hundimiento)
      // Solo empieza cuando la clase Explosion pone showSunkenShip en true
      if (showSunkenShip) {
         image(boatFrames[sinkingFrame], gameBoard.getShipPosition()[1] * TILESIZE, gameBoard.getShipPosition()[0] * TILESIZE);

         // Cambio de cuadro cada 300ms
         if (millis() - sinkingTimer > 300) {
            if (sinkingFrame < 3) {
               sinkingFrame++;
               sinkingTimer = millis();
            }
         }

         // Cuando llega al final del desastre, sale el humo y luego el menú
         if (sinkingFrame == 3) {
            if (burningAnimations.isEmpty()) {
               int positionX = gameBoard.getShipPosition()[1] * TILESIZE;
               int positionY = gameBoard.getShipPosition()[0] * TILESIZE;
               // Creo una nueva animacion
               BurningAnimation newAnimation = new BurningAnimation(this, positionX, positionY, smokeSheet);
               burningAnimations.add(newAnimation); // y la agrego al array
            }

            // Doy un tiempo para ver el humo antes de ir a victoria
            if (millis() - sinkingTimer > 2500) {
               music.stop();
               standBy.loop();
               victoryMoment = millis();
               state = 2;
            }
         }
      }

      // Actualizar y dibujar mis listas de explosiones
      for (int i = explosions.size() - 1; i >= 0; i--) {
         Explosion e = explosions.get(i);
         e.update();
         e.display();
         if (e.isFinished()) {
            explosions.remove(i);
         }
      }

      // Dibujar el humo del barco
      for (int i = burningAnimations.size() - 1; i >= 0; i--) {
         BurningAnimation b = burningAnimations.get(i);
         b.update();
         b.display();
         if (b.isFinished()) {
            burningAnimations.remove(i);
         }
      }
      popMatrix();
      drawPanel();
   }

   void drawPanel() {

      stroke(0, 100, 200);
      strokeWeight(2);
      fill(5, 15, 50, 100); // Color normal
      rect(width - 210, 90, 180, 160, 1);

      if (soundOn) {
         image(soundSprites[0][0], width - 90, 90, 52, 63);
      } else {
         image(soundSprites[0][1], width - 84, 90, 52, 63);
      }

      if ((mouseX > width - 200) && (mouseX < width - 40)
              && (mouseY > 150) && mouseY < 190) {
         image(againHovered, width - 200, 150, BTN_SMALL_W, BTN_SMALL_H);
      } else {
         image(againBtn, width - 200, 150, BTN_SMALL_W, BTN_SMALL_H);
      }

      if ((mouseX > width - 200) && (mouseX < width - 40)
              && (mouseY > 200) && mouseY < 240) {
         image(exitHovered, width - 200, 200, BTN_SMALL_W, BTN_SMALL_H);
      } else {
         image(exitBtn, width - 200, 200, BTN_SMALL_W, BTN_SMALL_H);
      }

      // Rectángulo oscuro de fondo para el HUD
      fill(5, 15, 30);
      noStroke();
      rect(0, BOARDHEIGHT + 100, width, 60);
      stroke(0, 100, 200);
      line(0, BOARDHEIGHT + 100, width, BOARDHEIGHT + 100);

      // Mensajes del Comandante
      textAlign(LEFT, CENTER);
      textSize(18);
      fill(messageColor);
      text("> " + messageUI, 20, BOARDHEIGHT + 130);

      // Barra de carga de los cañones (Cooldown)
      float chargingTime = millis() - lastAttackTime;
      float progressBar = constrain(chargingTime / COOLDOWN, 0, 1);

      if (state == 1 && chargingTime >= COOLDOWN && (millis() - timerMessage > 2000)) {

         // Solo actualizamos si no estamos ya en modo READY para no saturar
         if (!messageUI.equals("PROYECTIL LANZADO... ESPERANDO IMPACTO")) {
            updateMessage("READY", false);
         }
      }

      fill(40);
      rect(width - 150, BOARDHEIGHT + 125, 130, 12, 5);
      fill(progressBar < 1 ? color(255, 150, 0) : color(0, 255, 100));
      rect(width - 150, BOARDHEIGHT + 125, 130 * progressBar, 12, 5);

   }

   void drawResetMenu() {
      image(bg, 0, 0);

      // Aplicamos el mismo desplazamiento que en el juego para que todo coincida
      pushMatrix();
      translate(275, 50);
      gameBoard.render();
      drawPanel();
      image(boatFrames[sinkingFrame], gameBoard.getShipPosition()[1] * TILESIZE, gameBoard.getShipPosition()[0] * TILESIZE);
      popMatrix();

      fill(0, 0, 0, 150);
      rect(0, 0, width, height);

      float timePassed = millis() - victoryMoment;
      float scale = constrain(timePassed / 1500.0f, 0, 1);

      pushMatrix();
      translate(width / 2, height / 2 - 70);
      scale(scale);
      textAlign(CENTER, CENTER);
      textSize(100);
      fill(255, 255, 0);
      text("VICTORIA!!", 0, 0);
      popMatrix();

      if (timePassed > 3000) {
         // Botón REINICIO
         if ((mouseX > width / 2 - 310) && (mouseX < width / 2 - 22)
                 && (mouseY > height / 2) && mouseY < height / 2 + 75) {
            image(againHovered, width / 2 - 310, height / 2, BTN_LARGE_W, BTN_LARGE_H);

         } else {
            fill(5, 15, 30);
            image(againBtn, width / 2 - 310, height / 2, BTN_LARGE_W, BTN_LARGE_H);
         }

         // Botón EXIT
         if ((mouseX > width / 2 + 5) && (mouseX < width / 2 + 295)
                 && (mouseY > height / 2 + 2) && (mouseY < height / 2 + 75)) {
            image(exitHovered, width / 2 + 5, height / 2, BTN_LARGE_W, BTN_LARGE_H);
         } else {
            image(exitBtn, width / 2 + 5, height / 2, BTN_LARGE_W, BTN_LARGE_H);
         }
      }
   }

   @Override
   public void mousePressed() {

      if (state == 0) {
         // Clicks en menú principal
         if ((mouseX > width / 2 - 300) && (mouseX < width / 2 - 20)
                 && (mouseY > height / 2) && mouseY < height / 2 + 70) {
            musicStart.stop();
            music.loop();

            state = 1;
         } else if ((mouseX > width / 2 + 50) && (mouseX < width / 2 + 300)
                 && (mouseY > height / 2) && (mouseY < height / 2 + 70)) {
            exit();
         }
      } else if (state == 1 && hits < 4) {
         // Lógica de ataque
         if (millis() - lastAttackTime > COOLDOWN) {
            int col = (mouseX - 275) / TILESIZE;
            int row = (mouseY - 50) / TILESIZE;

            if (row > 0 && col > 0 && row < ROWCOUNT && col < COLUMNCOUNT) {
               if (gameBoard.getCellValue(row, col) == ' ') {
                  lastAttackTime = millis();

                  // Reviso si impactó y lanzo la explosión
                  boolean result = reviewShot(row, col);
                  Explosion exp = new Explosion(this, col * TILESIZE, row * TILESIZE, explotionSheet, row, col, result, bombDrop, bombExp);
                  explosions.add(exp);
                  // Actualizo mensaje en panel
                  updateMessage("LAUNCH", false);
               }
            }
         }
         // Settings
         if ((mouseX > width - 90 && mouseX < width - 48) && (mouseY > 90 && mouseY < 138)) {
            soundOn = !soundOn;
            applySoundSettings();
         } else if ((mouseX > width - 200) && (mouseX < width - 40)
                 && (mouseY > 150) && mouseY < 190) {
            reStartGame();
         } else if ((mouseX > width - 200) && (mouseX < width - 40)
                 && (mouseY > 200) && mouseY < 240) {
            exit();
         }

      } else if (state == 2 && millis() - victoryMoment > 3000) {
         // Reiniciar juego
         if (mouseX > width / 2 - 150 && mouseX < width / 2 + 150 && mouseY > height / 2 + 20 && mouseY < height / 2 + 60) {
            reStartGame();
         } else if (mouseX > width / 2 + 5 && mouseX < width / 2 + 295 && mouseY > height / 2 + 5 && mouseY < height / 2 + 75) {
            exit();
         }
      }
   }

   void reStartGame() {
      standBy.stop();
      music.loop();
      state = 1;
      hits = 0;
      sinkingFrame = 0;
      showSunkenShip = false;
      gameBoard.initialize();
      gameBoard.placeShip();
      explosions.clear();
      burningAnimations.clear();
      messageUI = "NUEVA MISIÓN: BUSCAR Y DESTRUIR";
   }

   // Compruebo si el disparo dio en el barco de 2x2
   public boolean reviewShot(int row, int col) {
      int[] shipPos = gameBoard.getShipPosition();
      boolean hit = false;

      if ((shipPos[0] == row && shipPos[1] == col) || (shipPos[0] == row && shipPos[1] + 1 == col)
              || (shipPos[0] + 1 == row && shipPos[1] == col) || (shipPos[0] + 1 == row && shipPos[1] + 1 == col)) {
         gameBoard.setCellValue(row, col, 'o');
         hits++;
         hit = true;
      } else {
         gameBoard.setCellValue(row, col, 'x');
      }
      timerMessage = millis();
      return hit;
   }

   void applySoundSettings() {
      float volume = soundOn ? 1.0f : 0.0f;

      music.amp(volume);
      musicStart.amp(volume);
      standBy.amp(volume);
      bombDrop.amp(volume);
      bombExp.amp(volume);
   }

   public void updateMessage(String type, boolean hit) {
      switch (type) {
         case "LAUNCH":
            messageUI = "PROYECTIL LANZADO... ESPERANDO IMPACTO";
            messageColor = color(200); // Gris
            break;

         case "RESULT":
            if (hit) {
               messageUI = "¡IMPACTO CONFIRMADO!";
               messageColor = color(0, 255, 100); // Verde
            } else {
               messageUI = "AGUA... DISPARO FALLIDO";
               messageColor = color(255, 50, 50); // Rojo
            }
            timerMessage = millis(); // Guardamos el momento del impacto
            break;

         case "READY":
            messageUI = "SISTEMAS EN LÍNEA - LISTO PARA ATACAR!!";
            messageColor = color(0, 255, 100); // Verde brillante
            break;

         case "RESET":
            messageUI = "NUEVA MISIÓN: BUSCAR Y DESTRUIR";
            messageColor = color(200);
            break;
      }
   }
}
