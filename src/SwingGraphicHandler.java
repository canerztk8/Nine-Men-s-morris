import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Ellipse2D;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class SwingGraphicHandler {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Java Swing - Skalieren ohne dicke Linien");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 400);
        
        int[][] points = {
                    // Äußerer Ring
                    {0,0}, {3,0}, {6,0},
                    {0,3},        {6,3},
                    {0,6}, {3,6}, {6,6},
                    // Mittlerer Ring
                    {1,1}, {3,1}, {5,1},
                    {1,3},        {5,3},
                    {1,5}, {3,5}, {5,5},
                    // Innerer Ring
                    {2,2}, {3,2}, {4,2},
                    {2,3},        {4,3},
                    {2,4}, {3,4}, {4,4}
                };
                
        
        

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int panelWidth = getWidth();
                int panelHeight = getHeight();
                int padding = 100;
                int size = Math.min(panelWidth, panelHeight) - padding;
                
                double scale = (double) size / 6.0;
                
                int offsetX = (panelWidth - size) / 2;
                int offsetY = (panelHeight - size) / 2;
                g2d.translate(offsetX, offsetY);
                
                
                g2d.scale(scale, scale);

                g2d.setStroke(new BasicStroke(10.0f / (float) scale));

                g2d.setColor(Color.BLACK);
                
                g2d.drawRect(0, 0, 6, 6);
                g2d.drawRect(1, 1, 4, 4);
                g2d.drawRect(2, 2, 2, 2);
                g2d.drawLine(3, 0, 3, 2);
                g2d.drawLine(3, 4, 3, 6);
                g2d.drawLine(0, 3, 2, 3);
                g2d.drawLine(4, 3, 6, 3);

                

                // Punkte zeichnen
                double diameter = 0.15;
                double radius = diameter / 2.0;
                for (int[] p : points) {
                    double x = p[0] - radius;
                    double y = p[1] - radius;
                    
                    g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                }
            }
        };
        
        
        JButton[] buttons = new JButton[points.length];
        panel.setLayout(null);

        //Button-Positionen bei Größenänderung dynamisch anpassen
        Runnable updateButtonPositions = () -> {
            int panelWidth = panel.getWidth();
            int panelHeight = panel.getHeight();
            if (panelWidth == 0 || panelHeight == 0) return;
            
            int size = Math.min(panelWidth, panelHeight);
            double scale = (double) size / 6.0;
            
            int offsetX = (panelWidth - size) / 2;
            int offsetY = (panelHeight - size) / 2;
            int btnSize = Math.max((int) (0.15 * scale), 15); // Mindestgröße 15px

            for (int i = 0; i < points.length; i++) {
                int gridX = points[i][0];
                int gridY = points[i][1];

                int pixelX = offsetX + (int) (gridX * scale) - (btnSize / 2);
                int pixelY = offsetY + (int) (gridY * scale) - (btnSize / 2);

                buttons[i].setBounds(pixelX, pixelY, btnSize, btnSize);
            }
        };

        // Button und logik
        for (int i = 0; i < points.length; i++) {
            final int xCoord = points[i][0];
            final int yCoord = points[i][1];

            buttons[i] = new JButton();
            buttons[i].setOpaque(false);
            buttons[i].setContentAreaFilled(false);
            buttons[i].setBorderPainted(false);
            buttons[i].setFocusPainted(false);

            // Was beim Klick passieren soll
            buttons[i].addActionListener(e -> {
                System.out.println("X=" + xCoord + ", Y=" + yCoord);
            });

            panel.add(buttons[i]);
        }

        // Listener
        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateButtonPositions.run();
            }
        });

        frame.add(panel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}