package battleship2d.models;

import battleship2d.BattleShip2D;
import processing.core.PConstants;

public class Board {

   private final BattleShip2D parent;
   private final char[][] matrix;
   private final boolean[][] visible;
   private final int rows, cols;
   private final int[] shipPosition = new int[2];

   public Board(BattleShip2D parent, int rows, int cols) {
      this.parent = parent;
      this.rows = rows;
      this.cols = cols;
      this.matrix = new char[rows][cols];
      this.visible = new boolean[rows][cols];

      initialize();
      placeShip();
   }

   // Limpio el tablero (lo que antes hacías en initializeBoard)
   public void initialize() {
      for (int i = 0; i < rows; i++) {
         for (int j = 0; j < cols; j++) {
            matrix[i][j] = ' ';
            visible[i][j] = false;
         }
      }
   }

   // Pongo el barco (placeShip)
   public void placeShip() {
      // Uso lastPos que es rows - 2 para que no se salga
      int lastPos = rows - 2;
      shipPosition[0] = (int) (parent.random(lastPos) + 1);
      shipPosition[1] = (int) (parent.random(lastPos) + 1);
      // Lo imprimo en consola para poder testear mientras programo
      System.out.println("Barco en:\nFila " + shipPosition[0] + "\nCol " + shipPosition[1]);
   }

   // Dibujo el mapa (tu antiguo loadMap)
   public void render() {
      parent.textAlign(PConstants.CENTER, PConstants.CENTER);
      parent.textSize(parent.TILESIZE * 0.5f);
      String[] letters = {"A", "B", "C", "D", "E", "F", "G", "H"};

      for (int i = 0; i < rows; i++) {
         for (int j = 0; j < cols; j++) {
            float x = j * parent.TILESIZE;
            float y = i * parent.TILESIZE;
            float centerX = x + parent.TILESIZE / 2f;
            float centerY = y + parent.TILESIZE / 2f;

            parent.stroke(200);
            parent.strokeWeight(1);

            if (i == 0 || j == 0) {
               parent.fill(5, 15, 30);
               parent.rect(x, y, parent.TILESIZE, parent.TILESIZE);
               parent.fill(255);
               if (i == 0 && j > 0) {
                  parent.text(letters[j - 1], centerX, centerY);
               } else if (j == 0 && i > 0) {
                  parent.text(i, centerX, centerY);
               }
            } else {
               parent.image(parent.imgSea, x, y);
               parent.noFill();
               parent.rect(x, y, parent.TILESIZE, parent.TILESIZE);

               // Solo dibujo la marca si es visible
               if (visible[i][j]) {
                  if (matrix[i][j] == 'x') {
                     parent.fill(255, 0, 0);
                     parent.text("X", centerX, centerY);
                  } else if (matrix[i][j] == 'o') {
                     parent.fill(0, 255, 0);
                     parent.text("O", centerX, centerY);
                  }
               }
            }
         }
      }
   }

   // Getters y Setters necesarios para que la lógica siga funcionando
   public void setCellValue(int r, int c, char val) {
      matrix[r][c] = val;
   }

   public char getCellValue(int r, int c) {
      return matrix[r][c];
   }

   public void setVisible(int r, int c) {
      visible[r][c] = true;
   }

   public int[] getShipPosition() {
      return shipPosition;
   }
}
