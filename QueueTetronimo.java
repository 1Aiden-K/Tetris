import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Window;


public class QueueTetronimo extends JPanel{
    private Color blockColor;
    private int[][] blockLocation;
    private String blockType;

    public QueueTetronimo(String block){
        super();

        switch (block) {
            case "line":
                int[][] blockCoordsLine = {
                    {0, 2}, //block center
                    {0, 0},
                    {0, 1},
                    {0, 3}
                };
                blockLocation = blockCoordsLine;
                blockColor = Color.CYAN;
                blockType = "line";
                break;

            case "miniT":
                int[][] blockCoordsMiniT = {
                    {1, 1}, //block center
                    {0, 1},
                    {1, 0},
                    {1, 2}
                };
                blockLocation = blockCoordsMiniT;
                blockColor = Color.MAGENTA;
                blockType = "miniT";
                break;

            case "leftL":
                int[][] blockCoordsLeftL = {
                    {1, 1}, //block center
                    {0, 0},
                    {1, 0}, 
                    {1, 2}
                };
                blockLocation = blockCoordsLeftL;
                blockColor = Color.BLUE;
                blockType = "leftL";
                break;

            case "rightL":
                int[][] blockCoordsRightL = {
                    {1, 1},//block center
                    {0, 2},
                    {1, 0}, 
                    {1, 2}
                };
                blockLocation = blockCoordsRightL;
                blockColor = Color.ORANGE;
                blockType = "rightL";
                break;

            case "leftZ":
                int[][] blockCoordsLeftZ = {
                    {0, 1}, //block center
                    {0, 2},
                    {1, 1},
                    {1, 0}
                };
                blockLocation = blockCoordsLeftZ;
                blockColor = Color.GREEN;
                blockType = "leftZ";
                break;

            case "rightZ":
                int[][] blockCoordsRightZ = {
                    {0, 1}, //block center
                    {0, 0},
                    {1, 1},
                    {1, 2}
                };
                blockLocation = blockCoordsRightZ;
                blockColor = Color.RED;
                blockType = "rightZ";
                break;

            case "cube":
                int[][] blockCoordsCube = {
                    {0, 2},
                    {0, 1}, 
                    {1, 1},
                    {1, 2}
                };
                blockLocation = blockCoordsCube;
                blockColor = Color.YELLOW;
                blockType = "cube";
                break;

            default:
                throw new IllegalArgumentException("Unknown block type: " + block);
        }
    }
    
    public int getFrameWidth() {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window instanceof JFrame) {
            return ((JFrame) window).getWidth();
        }
        return -1;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        int gridCols = 6; // Number of columns in the queue grid
        int gridRows = 18; // Number of rows in the queue grid

        int gridNum = 50;
        int interval = getFrameWidth() / gridNum;

        
    }
}