import java.util.Random; // For selecting the start player Random.

public class Game {

    //graphic referenz (neu von mir eingefügt)
    SwingGraphicHandler graphic;

    // GAME BOARD
    private char[] board;
    private int selectedPosition = -1;

    // PLAYERS
    Random random = new Random();
    private char currentPlayer; // it will be selected randomly.
    private int whiteStonesToPlace = 9;
    private int blackStonesToPlace = 9;
    private boolean mustRemoveStone = false; // After the Mill, that shows if the player must remove a Stone.

    public Game() { // Game Board

        if (random.nextBoolean()) { // Random Starting player selection.
            currentPlayer = 'W';
        } else {
            currentPlayer = 'S';
        }

        board = new char[24];
        for (int i = 0; i < board.length; i++) {
            board[i] = 'L';
        }
    }

    // All the Mills on the board.
    private final int Mills[][] = {
            { 0, 1, 2 }, { 3, 4, 5 }, { 6, 7, 8 }, { 9, 10, 11 },
            { 12, 13, 14 }, { 15, 16, 17 }, { 18, 19, 20 }, { 21, 22, 23 },
            { 0, 9, 21 }, { 3, 10, 18 }, { 6, 11, 15 }, { 1, 4, 7 },
            { 16, 19, 22 }, { 8, 12, 17 }, { 5, 13, 20 }, { 2, 14, 23 }
    };

    private final int neighbors[][] = { // Define the neighbours of points.
            { 1, 9 }, { 0, 2, 4 }, { 1, 14 }, { 4, 10 }, { 1, 3, 5, 7 }, { 4, 13 }, { 7, 11 }, { 4, 6, 8 }, { 7, 12 },
            { 0, 10, 21 }, // as an Example, this ones from 0,1,2,3,4,5,6,7,8,9
            { 3, 9, 11, 18 }, { 6, 10, 15 }, { 8, 13, 17 }, { 5, 12, 14, 20 }, { 2, 13, 23 }, // from 10 to 14
            { 11, 16 }, { 15, 17, 19 }, { 12, 16 }, // 15 to 17
            { 10, 19 }, { 16, 18, 20, 22 }, { 13, 19 }, // 18 to 20
            { 9, 22 }, { 19, 21, 23 }, { 14, 22 } // 21 to 23
    };

    public boolean isNeighbor(int from, int to) {
        for (int nachbarn : neighbors[from]) {
            if (nachbarn == to) {
                return true;
            }
        }
        return false;
    }

    public int countStonesOnBoard(char player) {
        int count = 0;
        for (int i = 0; i < board.length; i++) {
            if (board[i] == player) {
                count++;
            }
        }
        return count;
    }

    public char getStoneAt(int position) { // Reads the stone at the given position on the board.
        return board[position];

    }

    public char getCurrentPlayer() { // Reads the current player, whose turn it is.
        return currentPlayer;
    }

    private char getOpponentPlayer() { // Gets info about the opponent.
        if (currentPlayer == 'W') {
            return 'S';
        } else {
            return 'W';
        }
    }

    // Returns -1 when no stone is selected.
    public int getSelectedPosition() {
        return selectedPosition;
    }

    // Returns true when the click selects a stone or completes an action.
    public boolean click(int position) {
        if (position < 0 || position >= board.length || winner != 'L') {
            return false;
        }
        if (mustRemoveStone()) {
            return removeStone(position);
        }
        if (isPlacementPhase()) {
            return placeStone(position);
        }
        if (board[position] == currentPlayer) {
            selectedPosition = position;
            return true;
        }
        if (selectedPosition == -1 || !moveStone(selectedPosition, position)) {
            return false;
        }
        selectedPosition = -1;
        return true;
    }


    // Returns legal destinations for the current player's stone without moving it.
    public int[] getValidMoves(int from) {
        int[] destinations = new int[board.length];
        int count = 0;
        for (int to = 0; to < board.length; to++) {
            if (canMoveStone(from, to)) {
                destinations[count++] = to;
            }
        }
        return java.util.Arrays.copyOf(destinations, count);
    }

    private boolean canMoveStone(int from, int to) {
        if (winner != 'L' || mustRemoveStone() || isPlacementPhase()) {
            return false;
        }
        if (from < 0 || from >= board.length || to < 0 || to >= board.length) {
            return false;
        }
        if (board[from] != currentPlayer || board[to] != 'L') {
            return false;
        }

        int stoneCount = countStonesOnBoard(currentPlayer);
        return stoneCount == 3 || (stoneCount > 3 && isNeighbor(from, to));
    }

    public boolean moveStone(int from, int to) {
        if (!canMoveStone(from, to)) {
            return false;
        }


        board[from] = 'L';
        board[to] = currentPlayer;
        if (isInMill(to, currentPlayer)) {
            mustRemoveStone = true;
        } else {
            switchPlayer();
        }
        return true;

    }

    public boolean mustRemoveStone() { // Checks if the current player must remove a stone.
        return mustRemoveStone;
    }

    public boolean placeStone(int position) { // Place the stone if the position is valid.

        if (winner == 'W' || winner == 'S') {
            return false;
        }

        if (position < 0 || position >= board.length) {
            return false;
        }

        if (mustRemoveStone) {
            return false;

        }

        if (board[position] != 'L') {
            return false;
        }

        // Checks if the player has stones left.
        if (currentPlayer == 'W' && whiteStonesToPlace == 0) {
            return false;
        }

        if (currentPlayer == 'S' && blackStonesToPlace == 0) {
            return false;
        }

        board[position] = currentPlayer;

        if (currentPlayer == 'W') {
            whiteStonesToPlace--;
        } else {
            blackStonesToPlace--;
        }

        // if the player in mills position he must remove a stone. else turn switches.
        if (isInMill(position, currentPlayer)) {
            mustRemoveStone = true;
        } else {
            switchPlayer();
        }

        return true;

    }

    public boolean removeStone(int position) { // Removes the stone if the position is valid.

        if (winner == 'W' || winner == 'S') {
            return false;
        }

        if (position < 0 || position >= board.length) {
            return false;
        }

        if (!mustRemoveStone) {
            return false;
        }

        if (board[position] != getOpponentPlayer()) {
            return false;
        }

        if (isInMill(position, getOpponentPlayer()) && hasStoneOutsideMill(getOpponentPlayer())) {
            return false;
        }

        board[position] = 'L';
        mustRemoveStone = false;
        //von mir eingefügt
        graphic.changeRemoveState();

        if (whiteStonesToPlace == 0 && blackStonesToPlace == 0 && countStonesOnBoard(getOpponentPlayer()) < 3) {
            winner = currentPlayer;
            //neu von mir eingefügt
            graphic.win(winner);
        } else {
            switchPlayer();
        }

        return true;

    }

    private void switchPlayer() { // Switches the current player.
        if (currentPlayer == 'W') {
            currentPlayer = 'S';
        } else {
            currentPlayer = 'W';
        }

        if (whiteStonesToPlace == 0 && blackStonesToPlace == 0 && hasValidMove(currentPlayer) == false) { // checkks if
                                                                                                          // the game
                                                                                                          // ended.
            winner = getOpponentPlayer();
        }

    }

    // Checks if the players are still placing their stones.
    public boolean isPlacementPhase() {
        if (whiteStonesToPlace == 0 && blackStonesToPlace == 0) {
            return false;
        }
        return true;
    }

    // Checks if there is a mill formed by a player.
    public boolean isMill(int a, int b, int c, char player) {
        return board[a] == player && board[b] == player && board[c] == player;
    }

    public boolean isInMill(int position, char player) { // Checks if the stone at the given position is part of a mill.
        for (int[] mill : Mills) {
            if (mill[0] == position || mill[1] == position || mill[2] == position) {
                if (isMill(mill[0], mill[1], mill[2], player)) {
                    //von mir eingefügt
                    graphic.changeRemoveState();
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasStoneOutsideMill(char player) { // check if the player has stones outside of the mill

        for (int i = 0; i < board.length; i++) {
            if (board[i] == player && !isInMill(i, player)) {
                return true;
            }
        }
        return false;
    }

    // Winner check
    private char winner = 'L'; // L means no winner yet,

    public char getWinner() {
        return winner;
    }

    public boolean hasValidMove(char player) { // Checks if the current player has a valid move.

        if (countStonesOnBoard(player) < 3) {
            return false;
        }

        if (countStonesOnBoard(player) == 3) {
            for (int i = 0; i < board.length; i++) {
                if (board[i] == 'L') {
                    return true;
                }

            }
            return false;
        }

        for (int i = 0; i < board.length; i++) {
            if (board[i] == player) {
                for (int neighbor : neighbors[i]) {
                    if (board[neighbor] == 'L') {
                        return true;
                    }

                }
            }
        }
        return false;
    }

    //neu von mir eingefügt

    public void set_graphic(SwingGraphicHandler graphic){
        this.graphic = graphic;
    }

}
