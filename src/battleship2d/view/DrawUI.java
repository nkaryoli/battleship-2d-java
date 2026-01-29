package view;

import processing.core.PApplet;
import processing.core.PImage;

public class DrawUI {

   public static void startMenu(PApplet app, PImage imgBg, PImage startBtn, PImage startHovered, PImage exitBtn, PImage exitHovered) {
      app.background(5, 15, 30);
      app.image(imgBg, 0, 0);

      // Botón START
      if ((app.mouseX > app.width / 2 - 310) && (app.mouseX < app.width / 2 - 22)
              && (app.mouseY > app.height / 2) && app.mouseY < app.height / 2 + 75) {
         app.image(startHovered, app.width / 2 - 310, app.height / 2);

      } else {
         app.fill(5, 15, 30);
         app.image(startBtn, app.width / 2 - 310, app.height / 2);
      }

      // Botón EXIT
      if ((app.mouseX > app.width / 2 + 5) && (app.mouseX < app.width / 2 + 295)
              && (app.mouseY > app.height / 2 +2) && (app.mouseY < app.height / 2 + 75)) {
         app.image(exitHovered, app.width / 2 + 5, app.height / 2);

      } else {
         app.image(exitBtn, app.width / 2 + 5, app.height / 2);

      }
   }
}
