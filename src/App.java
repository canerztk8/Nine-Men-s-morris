public class App {
    public static void main(String[] args) throws Exception {
        Game game = new Game();
        SwingGraphicHandler graphics = new SwingGraphicHandler(game);

        System.out.println("Starting player: " + game.getCurrentPlayer());
        
    }
}
