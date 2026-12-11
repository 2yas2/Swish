import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;

public class LaserPointer extends JWindow {
    private final static int TAILLE = 10;

    public LaserPointer(){
        setAlwaysOnTop(true);
        setVisible(false);
        setFocusableWindowState(false);
        // transparent background so only the red circle is visible, if the system can't do it we cut the window in a circle, else it stay a small red square
        GraphicsDevice ecran = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        if(ecran.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT)){
            setBackground(new Color(0,0,0,0));
        }
        else if(ecran.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSPARENT)){
            setShape(new Ellipse2D.Double(0,0,TAILLE,TAILLE));
        }
        setSize(TAILLE,TAILLE);
        setContentPane(new Rond());

    }

    // the window is changed in the Swing thread (EDT) and not in the thread of the session
    public void deplacer(int x, int y){
        SwingUtilities.invokeLater(() -> setLocation(x - TAILLE/2,y - TAILLE/2));
    }

    public void afficher(){
        SwingUtilities.invokeLater(() -> setVisible(true));
    }

    public void cacher(){
        SwingUtilities.invokeLater(() -> setVisible(false));
    }

    private class Rond extends JPanel{

        Rond(){
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            g.setColor(Color.RED);
            g.fillOval(0,0,TAILLE,TAILLE);
        }
    }

}
