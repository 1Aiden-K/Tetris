package src;
import javax.swing.*;
import java.awt.*;
// import java.awt.event.*;
// import java.util.HashSet;
// import java.util.Set;

public class TetrisPanel extends JPanel{
        private final TetrisEngine engine;

    public TetrisPanel(TetrisEngine engine) {
        super();
        this.engine = engine;
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int gridNum = 50;
        int interval = getWidth() / gridNum;

        //dimensions of the game area in grid cells
        int gridCols = 10; //number of columns in grid
        int gridRows = 20; //number of rows in  grid
        int borderPadding = 1; //padding around the grid inside the panel

        int blockAreaCols = gridCols + 2 * borderPadding;
        int blockAreaRows = gridRows + 2 * borderPadding;

        //find the top-left coordinate to center the game board
        int totalBlockWidth = interval * blockAreaCols;
        int totalBlockHeight = interval * blockAreaRows;
        int startX = (getWidth() - totalBlockWidth) / 2;
        int startY = (getHeight() - totalBlockHeight) / 2;

        //background panel
        g.setColor(Color.BLUE.darker().darker());
        g.fillRoundRect(startX, startY, totalBlockWidth, totalBlockHeight, interval, interval);

        //clear the inner playable area
        g.setColor(Color.BLACK);
        g.fillRect(startX + interval * borderPadding, 
                    startY + interval * borderPadding, 
                    interval * gridCols, 
                    interval * gridRows);

        if (engine.isPaused()){return;}//screen becomes black - prevents the player from planning in pause-time

        //draw placed blocks
        for (int row = 0; row < engine.getHeight(); row++) {
            for (int col = 0; col < engine.getWidth(); col++) {
                Color a = engine.getCell(row,col);
                if (a != null) {
                    g.setColor(a);
                    int x = startX + interval * (borderPadding + col);
                    int y = startY + interval * (borderPadding + row);
                    g.fillRect(x, y, interval, interval);
                }
            }
        }
       
        //draw active blocks
        if (engine.getFramesElapsed() > 1){
            for (int row = 3; row < engine.getActiveHeight(); row++) {
                    for (int col = 0; col < engine.getActiveWidth(); col++) {
                        Color a = engine.getActiveCell(row,col);
                        if (a != null) {
                            if (engine.getCurrentBlock().getBlockType().equals("line")){a = a.brighter();}//more accurate color
                            if (engine.isStalling()){
                                for (int[] i : engine.getCurrentBlock().getBlockLocation()){ {
                                    if (i[0] == row && i[1] == col){
                                        a = a.darker().darker();
                                    }
                                }
                            }
                            g.setColor(a);
                            int x = startX + interval * (borderPadding + col);
                            int y = startY + interval * (borderPadding + row-3);
                            g.fillRect(x, y, interval, interval);
                        }
                    }
                }
            }

            //grid lines
            g.setColor(Color.WHITE.darker());
            for (int i = 0; i <= gridCols; i++) {
                int x = startX + interval * (borderPadding + i);
                g.drawLine(x, startY + interval * borderPadding, x, startY + interval * (borderPadding + gridRows));
            }
            for (int i = 0; i <= gridRows; i++) {
                int y = startY + interval * (borderPadding + i);
                g.drawLine(startX + interval * borderPadding, y, startX + interval * (borderPadding + gridCols), y);
            }
        }
    }
}