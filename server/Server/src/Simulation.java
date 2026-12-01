import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public final class Simulation {

    private static final Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
    private static Robot robot;


    public Simulation() throws AWTException {
        robot = new Robot();
    }

    public void click(){
        int button = InputEvent.BUTTON1_DOWN_MASK;
        robot.mousePress(button);
        robot.mouseRelease(button);
    }

    public void move( int x, int y){
        Point position = MouseInfo.getPointerInfo().getLocation();
        int nvPx = position.x + x;
        int nvPy = position.y + y;

        if(nvPx < 0){
            nvPx =0;
        }
        if(nvPy < 0){
            nvPy =0;
        }
        if(nvPx > dim.width - 1){
            nvPx = dim.width - 1;
        }
        if(nvPy > dim.height - 1){
            nvPy = dim.height - 1;
        }
        robot.mouseMove(nvPx, nvPy);
    }

    public void scroll(int n) throws ProtocoleException{
        if (n < -64 || n > 64) {
            throw new ProtocoleException("SCROLL attend entre -64 et 64 crans");
        }
        robot.mouseWheel(-n);
    }


    public void pressKey( String key) throws ProtocoleException{
        int code = switch (key) {
            case "LEFT" -> KeyEvent.VK_LEFT;
            case "RIGHT" -> KeyEvent.VK_RIGHT;
            case "F5" -> KeyEvent.VK_F5;
            case "ESCAPE" -> KeyEvent.VK_ESCAPE;
            default -> throw new ProtocoleException("Illegal key.");
        };
        robot.keyPress(code);
        robot.keyRelease(code);
    }

}
