import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public final class Simulation {

    private static final Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
    private static Robot robot;
    private static LaserPointer lp;
    private int initPosX=-1;
    private int initPosY = -1;


    public Simulation() throws AWTException {
        robot = new Robot();
        lp = new LaserPointer();
    }

    public void click(String opt) throws ProtocoleException{
        int button;
        if(opt.equals("L")){
            button = InputEvent.BUTTON1_DOWN_MASK;
        }
        else if(opt.equals("R")){
            button =  InputEvent.BUTTON3_DOWN_MASK;
        }
        else if(opt.equals("DOUBLE")){
            button = InputEvent.BUTTON1_DOWN_MASK;
            robot.mousePress(button);
            robot.mouseRelease(button);
        }
        else{
            throw new ProtocoleException("unknown argument");
        }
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

    public void resetPos(){
        if(initPosX!=0 && initPosY!=0){
            robot.mouseMove(initPosX,initPosY);
        }
        else{
            robot.mouseMove(dim.width/2, dim.height/2);
        }
    }

    public void scroll(int n) throws ProtocoleException{
        if (n < -64 || n > 64) {
            throw new ProtocoleException("SCROLL attend entre -64 et 64 crans");
        }
        robot.mouseWheel(-n);
    }

    public void laser(int px,int py){
        int posX = px * (dim.width-1)/1000;
        int posY = py * (dim.height-1)/1000;
        lp.deplacer(posX,posY);
    }

    public void laserOn(){
        Point position = MouseInfo.getPointerInfo().getLocation();
        initPosX = position.x;
        initPosY = position.y;
        robot.mouseMove(dim.width - 1, dim.height - 1);
        lp.afficher();
    }

    public void laserOff(){
        resetPos();
        lp.cacher();
    }


    public void pressKey( String key) throws ProtocoleException{
        int code = switch (key) {
            case "PREV" -> KeyEvent.VK_LEFT;
            case "NEXT" -> KeyEvent.VK_RIGHT;
            case "F5" -> KeyEvent.VK_F5;
            case "ESC" -> KeyEvent.VK_ESCAPE;
            default -> throw new ProtocoleException("Unknown key.");
        };
        robot.keyPress(code);
        robot.keyRelease(code);
    }

}
