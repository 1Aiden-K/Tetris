package src;
// import javax.swing.*;
import java.awt.*;
// import java.awt.event.*;
// import java.util.HashSet;
// import java.util.Set;

public class Tetronimo {
    private final TetrisEngine engine;

    private int[][] blockLocation;
        public int[][] getBlockLocation(){return blockLocation;}
    private Color blockColor;
        public Color getBlockColor(){return blockColor;}
    private String blockType;
        public String getBlockType(){return blockType;}


    public Tetronimo(String type, TetrisEngine engine){
        this.engine = engine;
        switch (type) {
            case "line":
                int[][] blockCoordsLine = {
                    {3, 5}, //block center
                    {3, 3},
                    {3, 4},
                    {3, 6}
                };
                blockLocation = blockCoordsLine;
                blockColor = Color.CYAN.brighter();
                blockType = "line";
                break;

            case "miniT":
                int[][] blockCoordsMiniT = {
                    {4, 4}, //block center
                    {3, 4},
                    {4, 3},
                    {4, 5}
                };
                blockLocation = blockCoordsMiniT;
                blockColor = Color.MAGENTA;
                blockType = "miniT";
                break;

            case "leftL":
                int[][] blockCoordsLeftL = {
                    {4, 4}, //block center
                    {3, 3},
                    {4, 3}, 
                    {4, 5}
                };
                blockLocation = blockCoordsLeftL;
                blockColor = Color.BLUE;
                blockType = "leftL";
                break;

            case "rightL":
                int[][] blockCoordsRightL = {
                    {4, 4},//block center
                    {3, 5},
                    {4, 3}, 
                    {4, 5}
                };
                blockLocation = blockCoordsRightL;
                blockColor = Color.ORANGE;
                blockType = "rightL";
                break;

            case "leftZ":
                int[][] blockCoordsLeftZ = {
                    {3, 4}, //block center
                    {3, 5},
                    {4, 4},
                    {4, 3}
                };
                blockLocation = blockCoordsLeftZ;
                blockColor = Color.GREEN;
                blockType = "leftZ";
                break;

            case "rightZ":
                int[][] blockCoordsRightZ = {
                    {3, 4}, //block center
                    {3, 3},
                    {4, 4},
                    {4, 5}
                };
                blockLocation = blockCoordsRightZ;
                blockColor = Color.RED;
                blockType = "rightZ";
                break;

            case "cube":
                int[][] blockCoordsCube = {
                    {3, 5},
                    {3, 4}, 
                    {4, 4},
                    {4, 5}
                };
                blockLocation = blockCoordsCube;
                blockColor = Color.YELLOW;
                blockType = "cube";
                break;

            default:
                throw new IllegalArgumentException("Unknown block type: " + type);
        }
    }

    public boolean isOnFloor() {
        for (int j = blockLocation.length-1; j >=0; j--){
            int [] i = blockLocation[j];
            //out of the box or occupied by placed block
            if (i[0] - 2 >= engine.getHeight() || engine.getCell(i[0] -2, i[1]) != null) {
                //lose condition
                if (!blockType.equals("line") && i[0] <= 4 && engine.findFullRow() == -1){
                    engine.setGameOver(true);
                }else if (i[0] <= 3 && engine.findFullRow() == -1){
                    engine.setGameOver(true);
                }
                return true;
            }
        }
        return false;
    }

    public void rotate(){//use inverse of points to rotate and reflections
        engine.setStall(false);//resets placement cooldown

        if (blockType.equals("cube")){return;}//cubes don't rotate

        //remove current block from grid
        for (int[] i : blockLocation){
            engine.setActiveGrid(i[0], i[1], null);
        }

        //centering the block around the origin
        int rowOffset = blockLocation[0][0];
        int colOffset = blockLocation[0][1];

        int[][] centeredLocation = new int[4][2];

        for (int i = 0; i < centeredLocation.length; i++){
            centeredLocation[i][0] = blockLocation[i][0] - rowOffset;
            centeredLocation[i][1] = blockLocation[i][1] - colOffset;
        }

        //rotating the shape around the center
        for (int i = 0; i < centeredLocation.length; i++){
            int temp = centeredLocation[i][0];
            centeredLocation[i][0] = centeredLocation[i][1];
            centeredLocation[i][1] = -1 * temp;
        }

        //adds back in block offset
        for (int i = 0; i < centeredLocation.length; i++){
            blockLocation[i][0] = centeredLocation[i][0] + rowOffset;
            blockLocation[i][1] = centeredLocation[i][1] + colOffset;
        }

        int blockXDelta = 0;
        int blockYDelta = 0;
        //checks if rotated block is in grid and corrects it
        for (int j = 0; j < blockLocation.length; j++) {
            int[] i = blockLocation[j];
            if (i[1] > 9){
                blockXDelta--; 
            }
            if (i[1] < 0){
                blockXDelta++;
            }
            if (i[0] > 22){
                blockYDelta--;
            }
        }

        for (int k = 0; k < blockLocation.length; k++){
            blockLocation[k][1] += blockXDelta;
            blockLocation[k][0] += blockYDelta;
        }

        //checks if rotated shape overlaps
        boolean isInPlacedBlock = false;
        for (int j = blockLocation.length-1; j >=0; j--){
            int [] i = blockLocation[j];
            //occupied by placed block
            if (i[0] > 3 && engine.getCell(i[0]-3, i[1]) != null) {
                isInPlacedBlock = true;
            }
        }
        //shifts block up if it is in an existing block
        while (isInPlacedBlock){
            for (int k = 0; k < blockLocation.length; k++){
                blockLocation[k][0]--;
            }

            isInPlacedBlock = false;
            //checks if it overlaps
            for (int j = blockLocation.length-1; j >=0; j--){
                int [] i = blockLocation[j];
                //occupied by placed block
                if (i[0] == 2){
                    if (isOnFloor()){
                        return;
                    }else{
                        break;
                    }
                }
                if (engine.getCell(i[0] -3, i[1]) != null) {
                    isInPlacedBlock = true;
                }
            }
        }

        //place block in new position
        for (int[] i : blockLocation){
            engine.setActiveGrid(i[0],i[1], blockColor);
        }
    }

    public void moveLeft(){
        engine.setStallFrame(engine.getStallFrame() + 2);
        //check if movement to the left is possible
        for (int[] i : blockLocation) {
            if (i[0] >= 3){
                if (i[1] - 1 < 0 || engine.getCell(i[0] - 3, i[1] - 1) != null) {
                    //System.out.println("StopGoingLeft");
                    return;
                }
            }
        }

        //remove current block from grid
        for (int[] i : blockLocation){
            engine.setActiveGrid(i[0],i[1], null);
        }

        //move block left
        for (int j = 0; j < blockLocation.length; j++){
            blockLocation[j][1]--;
        }

        //place block in new position
        for (int[] i : blockLocation){
            engine.setActiveGrid(i[0],i[1], blockColor);
        }
    }

    public void moveRight(){//look at moveLeft for equivalent code with comments
        engine.setStallFrame(engine.getStallFrame() + 2);
        for (int[] i : blockLocation) {
            if (i[0] >= 3){
                if (i[1] + 1 >= engine.getActiveWidth() || engine.getCell(i[0] - 3, i[1] + 1) != null){
                    //System.out.println("StopGoingRight");
                    return;
                }
            }
        }

        for (int[] i : blockLocation){
            engine.setActiveGrid(i[0],i[1], null);
        }

        for (int j = 0; j < blockLocation.length; j++){
            blockLocation[j][1]++;
        }

        for (int[] i : blockLocation){
            engine.setActiveGrid(i[0],i[1], blockColor);
        }

        //gamePanel.repaint();
    }

    public void moveActiveDown(){
        engine.setStall(false); //resets cooldown
        for (int[] i : blockLocation){
            if (i[0] >= 22 || isOnFloor()){
                return;
            }
        }
        //remove current block from grid
        for (int[] i : blockLocation){
            engine.setActiveGrid(i[0], i[1], null);
        }

        //move block down
        for (int j = 0; j < blockLocation.length; j++){
            blockLocation[j][0]++;
        }

        //place block in new position
        for (int[] i : blockLocation){
            engine.setActiveGrid(i[0], i[1], blockColor);
        }
    }

}
