import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

public class MuehleServer {
    public static void main(String[] args) throws IOException {
        // Test the game on this computer.
        InetAddress localAddress = InetAddress.getByName("127.0.0.1");

        // Start the server on port 5000.
        try (ServerSocket server = new ServerSocket(5000, 2, localAddress)) {
            System.out.println("Warte auf den ersten Spieler...");

            // Wait for the first player.
            try (Socket firstPlayer = server.accept();
                 PrintWriter firstOutput = new PrintWriter(firstPlayer.getOutputStream(), true)) {
                // Tell the first player to wait for an opponent.
                firstOutput.println("WAIT");
                System.out.println("Warte auf den zweiten Spieler...");

                // Keep the first player connected and wait for the second.
                try (Socket secondPlayer = server.accept();
                     PrintWriter secondOutput = new PrintWriter(secondPlayer.getOutputStream(), true)) {
                    // Create one game for both players.
                    Game game = new Game();

                    // The first player is white. The second player is black.
                    firstOutput.println("START W");
                    secondOutput.println("START S");

                    // Read all 24 spots on the board.
                    // L means empty, W means white, and S means black.
                    StringBuilder board = new StringBuilder(24);
                    for (int position = 0; position < 24; position++) {
                        board.append(game.getStoneAt(position));
                    }

                    // Tell the players whose turn it is and what the board looks like.
                    // PLACE means players are placing stones. -1 means no spot is selected.
                    String state = "STATE " + game.getCurrentPlayer() + " PLACE -1 " + board;

                    // Send the same starting board to both players.
                    firstOutput.println(state);
                    secondOutput.println(state);
                    System.out.println("Beide Spieler sind verbunden.");
                }
            }
        }
        // This test ends after both players get the starting board.
    }
}


/*
PowerShell (project folder):

$build = New-Item -ItemType Directory -Force -Path (Join-Path $env:TEMP "muehle-demo")
javac -encoding UTF-8 -d $build.FullName src\*.java
java -cp $build.FullName MuehleServer

PowerShell :

$first = [System.Net.Sockets.TcpClient]::new("127.0.0.1", 5000)
$firstReader = [System.IO.StreamReader]::new($first.GetStream())
$firstReader.ReadLine()    # WAIT

$second = [System.Net.Sockets.TcpClient]::new("127.0.0.1", 5000)
$secondReader = [System.IO.StreamReader]::new($second.GetStream())
$firstReader.ReadLine()    # START W
$secondReader.ReadLine()   # START S
$firstReader.ReadLine()    # STATE
$secondReader.ReadLine()   # Same STATE

$firstReader.Dispose()
$secondReader.Dispose()
$first.Dispose()
$second.Dispose()
*/