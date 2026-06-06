package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

/**
 * Complete game state sent from the server to both clients.
 * The server is the single source of truth for the board and turns.
 */
public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;

    private char[][] board;
    private char currentTurn;
    private char winner;
    private boolean draw;
    private boolean gameStarted;
    private String message;

    public GameState(char[][] board, char currentTurn, char winner, boolean draw, boolean gameStarted, String message) {
        this.board = copyBoard(board);
        this.currentTurn = currentTurn;
        this.winner = winner;
        this.draw = draw;
        this.gameStarted = gameStarted;
        this.message = message;
    }

    private char[][] copyBoard(char[][] source) {
        char[][] copy = new char[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                copy[i][j] = source[i][j];
            }
        }
        return copy;
    }

    public char[][] getBoard() {
        return copyBoard(board);
    }

    public char getCurrentTurn() {
        return currentTurn;
    }

    public char getWinner() {
        return winner;
    }

    public boolean isDraw() {
        return draw;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public String getMessage() {
        return message;
    }
}
