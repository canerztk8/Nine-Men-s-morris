import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class MuehleServer {
    private Player white;
    private Player black;
    // start the game when both players are here
    private Game game;

    public static void main(String[] args) throws IOException {
        // Run the demo on this computer.
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");
        MuehleServer match = new MuehleServer();

        try (ServerSocket server = new ServerSocket(5000, 2, localAddress)) {
            System.out.println("Warte auf den ersten Spieler...");
            while (true) {
                Socket socket = server.accept();
                // Read from each player, even when it is the other player's turn.
                new Thread(() -> match.serve(socket)).start();
            }
        }
    }

    private void serve(Socket socket) {
        Player player = null;
        try (socket;
             var input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             var output = new PrintWriter(socket.getOutputStream(), true)) {
            player = new Player(socket, output);
            if (!join(player)) {
                return;
            }

            // one line per command, null means the client disconnected
            String message;
            while ((message = input.readLine()) != null) {
                handleMessage(player, message);
            }
        } catch (IOException e) {
            // A lost connection ends the match, just like leaving the game.
        } finally {
            leave(player);
        }
    }

    // Only one thread can change the match at a time.
    private synchronized boolean join(Player player) {
        if (white == null) {
            white = player;
            player.output().println("WAIT");
            System.out.println("Warte auf den zweiten Spieler...");
        } else if (black == null) {
            black = player;
            game = new Game();
            // send each player their own color
            white.output().println("START W");
            black.output().println("START S");
            sendState();
            System.out.println("Beide Spieler sind verbunden.");
        } else {
            player.output().println("ERROR MATCH_IN_PROGRESS");
            return false;
        }
        return true;
    }

    private synchronized void handleMessage(Player player, String message) {
        if (player != white && player != black) {
            return;
        }
        // players can quit on either turn
        if (message.equals("QUIT")) {
            leave(player);
            return;
        }
        if (game == null) {
            player.output().println("ERROR WAITING_FOR_OPPONENT");
            return;
        }

        // A click contains one board position from 0 to 23.
        if (!message.matches("CLICK ([0-9]|1[0-9]|2[0-3])")) {
            player.output().println("ERROR INVALID_COMMAND");
            return;
        }
        char color = player == white ? 'W' : 'S';
        if (color != game.getCurrentPlayer()) {
            player.output().println("ERROR NOT_YOUR_TURN");
            return;
        }
        // CLICK 4 means they clicked field 4
        int position = Integer.parseInt(message.substring("CLICK ".length()));
        if (!game.click(position)) {
            player.output().println("ERROR ILLEGAL_MOVE");
            return;
        }

        // Send the updated board to both players after an accepted click.
        sendState();
        // tell both players who won before closing the connections
        if (game.getWinner() != 'L') {
            sendBoth("END " + game.getWinner());
            closeMatch();
        }
    }

    private void sendState() {
        // L means empty, W means white, and S means black.
        StringBuilder board = new StringBuilder(24);
        for (int position = 0; position < 24; position++) {
            board.append(game.getStoneAt(position));
        }
        String phase = "MOVE";
        // after a mill, take a stone before the next turn
        if (game.mustRemoveStone()) {
            phase = "REMOVE";
        } else if (game.isPlacementPhase()) {
            phase = "PLACE";
        }
        // STATE <player to move> <phase> <selected position> <board>
        // -1 means no stone is selected
        sendBoth("STATE " + game.getCurrentPlayer() + " " + phase + " "
                + game.getSelectedPosition() + " " + board);
    }

    private void sendBoth(String message) {
        white.output().println(message);
        black.output().println(message);
    }

    private synchronized void leave(Player player) {
        if (player == null || (player != white && player != black)) {
            return;
        }
        if (black != null) {
            Player opponent = player == white ? black : white;
            // tell the other player who left
            opponent.output().println("ABORT " + (player == white ? "W" : "S"));
        }
        closeMatch();
    }

    private void closeMatch() {
        Player first = white;
        Player second = black;
        // clear both spots for the next game
        white = null;
        black = null;
        game = null;
        closePlayer(first);
        if (second != null) {
            closePlayer(second);
        }
        System.out.println("Warte auf den ersten Spieler...");
    }

    private void closePlayer(Player player) {
        try {
            player.socket().close();
        } catch (IOException e) {
            System.err.println("Verbindung konnte nicht geschlossen werden: " + e.getMessage());
        }
    }

    private record Player(Socket socket, PrintWriter output) {}
}


/*
PowerShell (project folder):

$build = New-Item -ItemType Directory -Force -Path (Join-Path $env:TEMP "muehle-demo")
javac -encoding UTF-8 -d $build.FullName src\*.java
java -cp $build.FullName MuehleServer

PowerShell 2:

$first = [System.Net.Sockets.TcpClient]::new("127.0.0.1", 5000)
$firstReader = [System.IO.StreamReader]::new($first.GetStream())
$firstReader.ReadLine()    # WAIT

$second = [System.Net.Sockets.TcpClient]::new("127.0.0.1", 5000)
$secondReader = [System.IO.StreamReader]::new($second.GetStream())
$firstReader.ReadLine()    # START W
$secondReader.ReadLine()   # START S
$state = $firstReader.ReadLine()
$state
$secondReader.ReadLine()

$white = [System.IO.StreamWriter]::new($first.GetStream())
$black = [System.IO.StreamWriter]::new($second.GetStream())
$white.AutoFlush = $true
$black.AutoFlush = $true

if ($state.StartsWith("STATE W ")) {
    $current = $white
    $other = $black
} else {
    $current = $black
    $other = $white
}

$current.WriteLine("CLICK 4")
$firstReader.ReadLine()
$secondReader.ReadLine()
$other.WriteLine("CLICK 5")
$firstReader.ReadLine()
$secondReader.ReadLine()

$current.WriteLine("QUIT")
if ($state.StartsWith("STATE W ")) {
    $secondReader.ReadLine()  # ABORT W
} else {
    $firstReader.ReadLine()   # ABORT S
}

$firstReader.Dispose()
$secondReader.Dispose()
$first.Dispose()
$second.Dispose()
*/
