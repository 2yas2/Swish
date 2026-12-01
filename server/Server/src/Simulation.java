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

    public void move( int x, int y) throws ProtocoleException{
        Point position = MouseInfo.getPointerInfo().getLocation();
        if(((position.x + x < 0) || (position.x + x > dim.width-1)&& (position.y + y < 0) || (position.y + y > dim.height-1))){
            throw new ProtocoleException("Illegal position.");
        }
        robot.mouseMove(position.x + x, position.y + y);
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
