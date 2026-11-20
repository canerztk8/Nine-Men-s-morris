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
    Game game;
    public static void main(String[] args) {
        JFrame frame = new JFrame("Java Swing - Skalieren ohne dicke Linien");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 400);
        
        int[][] points = {
                    // Äußerer Ring
                    {0,0}, {3,0}, {6,0}, {6,3}, {6,6},{3,6},{0,6},{0,3},
                            
                      
                    // Mittlerer Ring
                    {1,1},{3,1},{5,1},{5,3},{5,5},{3,5},{1,5},{1,3},
                            
                      
                    // Innerer Ring
                    {2,2}, {3,2}, {4,2},{4,3}, {4,4},{3,4}, {2,4}, {2,3}
                            
                    
                };
                
        
        int padding = 100;

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int panelWidth = getWidth();
                int panelHeight = getHeight();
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
                double diameter = 0.4;
                double radius = diameter / 2.0;
                for (int[] p : points) {
                    double x = p[0] - radius;
                    double y = p[1] - radius;
                    
                    g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                }
                /*WIP
                Graphics2D black_pieces = (Graphics2D) g;
                Graphics2D white_pieces = (Graphics2D) g;
                black_pieces.setColor(Color.BLACK);
                white_pieces.setColor(Color.BLACK);
                for( int i = 0; i<24; i++){
                    har piece = game.getStoneAt(i);
                    if(piece != Null){
                        double x = points[i][0] - radius;
                        double y = points[i][1] - radius;

                        if(piece == 'S'){
                            black_pieces.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                        }
                        else{ white_pieces.fill(new Ellipse2D.Double(x, y, diameter, diameter));}
                    
                        
                    }

                }
                *///WIP
            }
        };
        
        
        JButton[] buttons = new JButton[points.length];
        panel.setLayout(null);

        //Button-Positionen bei Größenänderung dynamisch anpassen
        Runnable updateButtonPositions = () -> {
            int panelWidth = panel.getWidth();
            int panelHeight = panel.getHeight();
            if (panelWidth == 0 || panelHeight == 0) return;
            
            int size = Math.min(panelWidth, panelHeight)-padding;
            double scale = (double) size / 6.0;
            
            int offsetX = (panelWidth - size) / 2;
            int offsetY = (panelHeight - size) / 2;
            int btnSize = Math.max((int) (0.6 * scale), 15); // Mindestgröße 15px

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
            final int[] coord = {points[i][0], points[i][1]};

            buttons[i] = new JButton();
            buttons[i].setOpaque(false);
            buttons[i].setContentAreaFilled(false);
            buttons[i].setBorderPainted(false);
            buttons[i].setFocusPainted(false);

            // Was beim Klick passieren soll
            buttons[i].addActionListener(e -> {
                for (int j = 0; j < points.length; j++){
                    if(coord[0] == points[j][0]&& coord[1] == points[j][1] ){
                        System.out.println(coord[0]+" pos:"+j+"::"+coord[1]);
                    }
                    

                }
                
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