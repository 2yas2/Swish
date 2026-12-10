import javax.swing.*;
import java.awt.*;

public class LaserPointer extends JWindow {
    private final static int TAILLE = 10;

    public LaserPointer(){
        setAlwaysOnTop(true);
        setVisible(false);
        setFocusableWindowState(false);
        setBackground(new Color(0,0,0,0));
        setSize(TAILLE,TAILLE);
        setContentPane(new Rond());

    }

    public void deplacer(int x, int y){
        setLocation(x - TAILLE/2,y - TAILLE/2);
    }

    public void afficher(){
        setVisible(true);
    }

    public void cacher(){
        setVisible(false);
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
