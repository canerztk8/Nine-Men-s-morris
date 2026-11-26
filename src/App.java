public class App {
    public static void main(String[] args) throws Exception {
        new_game();  
    }

    public static void new_game(){
        Game game = new Game();
        SwingGraphicHandler graphics = new SwingGraphicHandler(game);
        game.set_graphic(graphics);

        System.out.println("Starting player: " + game.getCurrentPlayer());
    }
}
