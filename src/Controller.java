package src;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

public class Controller implements KeyListener{
    private final static Set<Integer> pressedKeys = new HashSet<>();
    private final static Set<Integer> handledKeys = new HashSet<>();

    private final TetrisEngine engine;

    public Controller(TetrisEngine engine){
        this.engine = engine;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        pressedKeys.add(e.getKeyCode());
    }

    @Override public void keyReleased(KeyEvent e) {
        pressedKeys.remove(e.getKeyCode());
        handledKeys.remove(e.getKeyCode());
    }
    @Override public void keyTyped(KeyEvent e) {}

    public void checkInputs(){
        int framesElapsed = engine.getFramesElapsed();
        if (pressedKeys.contains(KeyEvent.VK_UP) && !handledKeys.contains(KeyEvent.VK_UP)) {
            handledKeys.add(KeyEvent.VK_UP);
            engine.getCurrentBlock().rotate();
        }
        if (pressedKeys.contains(KeyEvent.VK_DOWN)) {
            System.out.println("down pressed");
            if (framesElapsed % 5 == 0){
                if (!engine.getCurrentBlock().isOnFloor()) {
                    engine.getCurrentBlock().moveActiveDown();
                }
            }
        }
        if (pressedKeys.contains(KeyEvent.VK_LEFT)) {
            System.out.println("left pressed");
            if (framesElapsed % 5 == 0){
                engine.getCurrentBlock().moveLeft();
            }
        }
        if (pressedKeys.contains(KeyEvent.VK_RIGHT)) {
            if (framesElapsed % 5 == 0){
                engine.getCurrentBlock().moveRight();
            }
        }
        if (pressedKeys.contains(KeyEvent.VK_SPACE)){
            //suboptimal but elegant
            while (!engine.getCurrentBlock().isOnFloor()){
                engine.getCurrentBlock().moveActiveDown();
            }
        }
    }
}
