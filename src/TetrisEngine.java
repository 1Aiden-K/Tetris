//this is the main class, just read the README once I get around to making documentation, if ever

package src;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class TetrisEngine{
    private static JFrame gameFrame;

    //graphic info
    private static GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices()[0];
    private final static String OS = System.getProperty("os.name");
    private final static Dimension SCREEN_SIZE = Toolkit.getDefaultToolkit().getScreenSize();
    private final static int SCREEN_W = (int)SCREEN_SIZE.getWidth();
    private final static int SCREEN_H = (int)SCREEN_SIZE.getHeight();
    private final static int FRAME_W = 1012;
    private final static int FRAME_H = 562;

    //graphical components
    private static CardLayout cardLayout;
    private static JPanel mainPanel;
    private static JLabel scoreLabel;
    private final static JPanel gameOverPanel = new JPanel();
    private static TetrisPanel gamePanel;

    //grid info
    private static Color[][] grid = new Color[20][10]; //placed blocks
        public Color getCell(int x, int y){return grid[x][y];}
        public int getWidth(){return grid[0].length;}
        public int getHeight(){return grid.length;}
        public void setGrid(int x, int y, Color c){grid[x][y] = c;}
    private static  Color[][] activeGrid = new Color[23][10]; //unplaced blocks, includes the initial extra 3 rows for block starting position
        public Color getActiveCell(int x, int y){return grid[x][y];}
        public int getActiveWidth(){return grid[0].length;}
        public int getActiveHeight(){return grid.length;}
        public void setActiveGrid(int x, int y, Color c){activeGrid[x][y] = c;}

    //gamestate info
    private static boolean gameOver;
        public void setGameOver(boolean g){gameOver = g;}
    private static boolean paused; public boolean isPaused(){return paused;}
    private static long cycle;
    private final static int frameRate = 60;
    private static int framesElapsed = 0; 
        public int getFramesElapsed(){return framesElapsed;}
    private static int linesCompleted = 0;
    private static boolean stall = false;
        public boolean isStalling(){return stall;}
        public void setStall(boolean s){stall = s;}
    private static int stallFrame = 0;
        public int getStallFrame(){return stallFrame;}
        public void setStallFrame(int f){stallFrame = f;}

    //block info
    private static final String[] queue = {"line", "miniT", "leftL", "rightL", "leftZ", "rightZ", "cube"};
    private static Tetronimo currentBlock;
        public Tetronimo getCurrentBlock(){return currentBlock;}

    //theading info
    private static int gameSessionId = 0;
    private static Thread gameThread;

    private static Controller inputs;
    
    public TetrisEngine(){
        gameFrame = new JFrame("Tetris");
        gamePanel = new TetrisPanel(this);

        gameOver = false;
        paused = true;
        cycle = System.currentTimeMillis();

        inputs = new Controller(this);

        gameFrame.setSize(FRAME_W, FRAME_H);
        gameFrame.setBackground(Color.BLACK);
        gameFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e)
            {
                System.exit(0);
            }
        });

        //set layout for the main frame
        gameFrame.setLayout(new BorderLayout());
            
        //setting up the window
        gameFrame.setLocation((SCREEN_W - FRAME_W)/2, (SCREEN_H - FRAME_H)/2);
        
        //Adding game components
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        //initialize panels
        gamePanel.setBackground(Color.BLACK);
        gameOverPanel.setBackground(Color.BLACK);

        //add panels to card layout container
        mainPanel.add(gamePanel, "GAME");
        mainPanel.add(gameOverPanel, "GAME_OVER");

        //add main panel to JFrame
        gameFrame.add(mainPanel, BorderLayout.CENTER);

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setForeground(Color.WHITE); //for visibility on dark background
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        scoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        scoreLabel.setBackground(Color.BLACK);
        scoreLabel.setOpaque(true);
        gameFrame.add(scoreLabel, BorderLayout.NORTH);
    }

    private static void initMenu(){
        JFrame a = gameFrame; //too lazy to change all the a's 

        //top menu bar
        JMenuBar menuBar = new JMenuBar();
        //menuBar.setBackground(Color.RED);

        JMenu graphicSettings = new JMenu("Graphics");

        //sets default size and location
        JMenuItem reset = new JMenuItem("Reset Window");
        reset.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    device.setFullScreenWindow(null);
                    a.setSize(FRAME_W, FRAME_H);
                    a.setLocation((SCREEN_W - FRAME_W)/2, (SCREEN_H - FRAME_H)/2);
                }
            });

        //toggles window fullscreen
        JMenuItem fullscreen = new JMenuItem("Toggle Fullscreen");
        fullscreen.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (OS.indexOf("Mac") == -1){
                        if (a.getSize().getWidth() < SCREEN_W){
                            device.setFullScreenWindow(a);
                        }else{
                            device.setFullScreenWindow(null);
                        }
                    }else{
                        if (a.getSize().getWidth() < SCREEN_W){
                            a.setSize(SCREEN_W, SCREEN_H);
                            a.setLocation(0,0);
                        }else{
                            a.setSize(FRAME_W, FRAME_H);
                            a.setLocation((SCREEN_W - FRAME_W)/2, (SCREEN_H - FRAME_H)/2);
                        }
                    }
                }
            });

        //adding to graphics
        graphicSettings.add(reset);
        graphicSettings.add(fullscreen);

        //closes window
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    a.dispose();
                }
            });

        //play/pause game
        JMenuItem pausePlay = new JMenuItem("Play");
        pausePlay.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (paused){
                        paused = false;
                        pausePlay.setText("Pause");
                    }else{
                        paused = true;
                        pausePlay.setText("Play");
                    }
                    gamePanel.repaint();
                }
        });

        //create new game
        JMenuItem newGame = new JMenuItem("New Game");
        newGame.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    newGame();
                }
        });

        //adding menu items
        menuBar.add(graphicSettings);
        menuBar.add(exit);
        menuBar.add(pausePlay);
        menuBar.add(newGame);

        a.setJMenuBar(menuBar);
    }

    private static void endGame(){
        //endSequence
        JLabel gameOverText = new JLabel("Game Over", SwingConstants.CENTER);
        gameOverText.setForeground(Color.RED);
        gameOverText.setFont(new Font("Arial", Font.BOLD, 32));
        gameOverText.setBackground(Color.BLACK);
        gameOverText.setOpaque(true);

        gameOverPanel.setLayout(new BorderLayout());
        gameOverPanel.add(gameOverText, BorderLayout.CENTER);

        //switch to game over screen
        SwingUtilities.invokeLater(() -> {
            cardLayout.show(mainPanel, "GAME_OVER");
            mainPanel.revalidate();
            mainPanel.repaint();
        });
    }

    public static void main(String[] args){//this is pretty much setup() to run's loop()
        SwingUtilities.invokeLater(() -> {
            TetrisEngine game = new TetrisEngine();
            initMenu();
            gameFrame.setVisible(true);
            
            //run game loop in a separate thread
            gameThread = new Thread(() -> game.run(gameSessionId));
            gameThread.start();
        });
    }
    
    private static void newGame(){
        gameThread.interrupt();

        //reset all instance varibles
        grid = new Color[20][10]; //placed blocks
        activeGrid = new Color[23][10]; //unplaced blocks
        gameOver = false;
        paused = false;;
        linesCompleted = 0;
        framesElapsed = 0;
        stall = false;
        stallFrame = 0;

        currentBlock = null;

        cardLayout.show(mainPanel, "GAME");
        mainPanel.revalidate();
        mainPanel.repaint();

        TetrisEngine game = new TetrisEngine();//creates new game object for new game, would have to be changed if a leaderboard functionality was added, but I don't think that will be added so I'm not gonna worry about it
        gameSessionId++;
        gameThread = new Thread(() -> game.run(gameSessionId));
        gameThread.start();
    }

    public void newBlock(String block){//this function sets active block into the grid, completes any full lines, and creates the new block
        //setting the previous block into grid
        if (currentBlock != null){//not needed initially when no block has ever existed
            for (int[] i : currentBlock.getBlockLocation()){
                grid[i[0]-3][i[1]] = currentBlock.getBlockColor();
                activeGrid[i[0]][i[1]] = null;
            }
        }

        completeRows();

        currentBlock = new Tetronimo(block, this);//using block as a prameter should make the logic easier when implementing the block queue and hold features
        //setting new block at top of active grid
        for (int[] i : currentBlock.getBlockLocation()){
            activeGrid[i[0]][i[1]] = currentBlock.getBlockColor();
        }
    }

    public void completeRows(){
        int fullRow = findFullRow();
        while (fullRow >= 0) {
            linesCompleted++;
            for (int j = fullRow; j > 0; j--) {
                grid[j] = grid[j - 1];
            }
            grid[0] = new Color[grid[0].length]; //clear top row
            fullRow = findFullRow();
        }
        SwingUtilities.invokeLater(() -> scoreLabel.setText("Score: " + linesCompleted));
    }

    public int findFullRow() {
        for (int i = grid.length-1; i >= 0; i--){
            boolean isFull = true;
            for (Color a : grid[i]) {
                if (a == null){
                    isFull = false;
                    break;
                }
            }
            if (isFull){
                return i;
            }
        }
        return -1;
    }

    public void run(int sessionId){//main gameplay loop
        newBlock(queue[(int)(Math.random()*7)]); //Starting block
        while (!gameOver && sessionId == gameSessionId && !Thread.currentThread().isInterrupted()) {
            long currentTime = System.currentTimeMillis();
            if (currentTime >= cycle + (1000 / frameRate)) {
                cycle = currentTime; //update cycle each iteration
                framesElapsed++;
                if (!paused) {
                    inputs.checkInputs();
                    if (currentBlock.isOnFloor()){
                        if (!stall){
                            stall = true;
                            stallFrame = framesElapsed;
                        }
                        if(stallFrame + 30 <= framesElapsed){
                            stall = false;
                            newBlock(queue[(int)(Math.random()*7)]);
                        }
                    }
                    int blockInterval;
                    if (linesCompleted/5 <= 4){blockInterval = 15 - 2 * (linesCompleted / 5);}
                    else if(linesCompleted/5 <= 9){blockInterval = 15 - 8 - ((linesCompleted / 5) - 3);}
                    else{blockInterval = 1;}
                    if (framesElapsed % (blockInterval) == 0 && !currentBlock.isOnFloor()){
                        currentBlock.moveActiveDown();
                    }
                    gamePanel.repaint();
                }
            }
            try {
                Thread.sleep(1); //yield to EDT
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        if (sessionId == gameSessionId) {
            endGame();
        } else {
            //this thread belongs to an old session, do nothing
        }
    }
};