import java.awt.AlphaComposite;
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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class SwingGraphicHandler {
    
    private Game game;
    private JFrame frame;
    private boolean remove_stone = false;

    public SwingGraphicHandler(Game game) {
        this.game = game;
        JFrame frame = new JFrame("Java Swing - Skalieren ohne dicke Linien");
        this.frame = frame;
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 400);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        
        String starting_player = "";
        if(game.getCurrentPlayer() == 'W'){ starting_player = "Weiß";}
        else{starting_player = "Schwarz";}
        JLabel first_player = new JLabel(starting_player);
        first_player.setBounds(0,200,100,250);
        
        int[][] points = {
            {0,0}, {3,0}, {6,0}, // 0, 1, 2 (Äußerer Ring oben)
            {1,1}, {3,1}, {5,1}, // 3, 4, 5 (Mittlerer Ring oben)
            {2,2}, {3,2}, {4,2}, // 6, 7, 8 (Innerer Ring oben)
            {0,3}, {1,3}, {2,3}, // 9, 10, 11 (Links Mitte vertikal)
            {4,3}, {5,3}, {6,3}, // 12, 13, 14 (Rechts Mitte vertikal)
            {2,4}, {3,4}, {4,4}, // 15, 16, 17 (Innerer Ring unten)
            {1,5}, {3,5}, {5,5}, // 18, 19, 20 (Mittlerer Ring unten)
            {0,6}, {3,6}, {6,6}  // 21, 22, 23 (Äußerer Ring unten)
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
                double diameter = 0.2;
                double radius = diameter / 2.0;
                for (int[] p : points) {
                    double x = p[0] - radius;
                    double y = p[1] - radius;
                    
                    g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                }
                

                int[] highlights = game.getValidMoves(game.getSelectedPosition());
                char player = game.getCurrentPlayer();
                for( int i = 0; i<24; i++){
                    char piece = game.getStoneAt(i);
                    double x = points[i][0] - radius;
                    double y = points[i][1] - radius;
                    
                    if(piece == 'S'){
                        g2d.setColor(Color.BLUE);
                        g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                    }
                    if(piece ==  'W'){ 
                        g2d.setColor(Color.RED);
                        g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                    }
                    
                    
                    g2d.setColor(Color.GREEN);
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                    if(remove_stone){ 
                        if(game.getStoneAt(i) != 'L' && game.getStoneAt(i) != player){
                            g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                        }
                    }
                    else if(game.isPlacementPhase()){
                        if( game.getStoneAt(i) == 'L'){
                            g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                        }
                    }
                    else{   
                        for( int j = 0; j < highlights.length; j++){
                            if (i == highlights[j] ) {
                                g2d.fill(new Ellipse2D.Double(x, y, diameter, diameter));
                            }
                        }
                    }
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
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
                        game.click(j);
                        panel.repaint();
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

        make_draw_button(panel);
        panel.add(first_player);
        frame.add(panel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public void win(char winner){
        String win_message = "unentschieden";
        if(winner == 'W'){ win_message = "Weiß hat gewonnen"; }
        if(winner == 'S'){ win_message = "Schwarz hat gewonnen";}
        int result = JOptionPane.showOptionDialog(null, "Game over", win_message, JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, new String[]{"Retry", "beenden"}, "Retry?");
        if(result == 0){
            this.frame.dispose();
            App.new_game();
        }
        if (result == 1){
            System.exit(0);
        }
    }

    public void changeRemoveState(){
        this.remove_stone = !this.remove_stone;
    };

    public void make_draw_button(JPanel panel){
        System.out.println("hi");
        JButton draw_button = new JButton();
        draw_button.setText("unentschieden");
        draw_button.addActionListener(e -> {
            win('L');
        });
        draw_button.setBounds(10,10,100,50);
        
        panel.add(draw_button);
        draw_button.setVisible(true);
        draw_button.repaint();
    }
}