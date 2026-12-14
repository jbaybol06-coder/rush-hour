package hu.nye.prt.rushhour.game;

import hu.nye.prt.rushhour.io.BoardFormat;
import hu.nye.prt.rushhour.io.BoardPrinter;
import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.model.Move;
import hu.nye.prt.rushhour.model.Side;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * One game of two-player Rush Hour. The human moves first, then the sides take turns
 * until a hero car leaves the board through its exit. Every move is written to the game log.
 */
public class Game {

    /** Turn limit that stops a game which would otherwise never end. */
    public static final int DEFAULT_MAX_TURNS = 1000;

    private static final Logger LOG = Logger.getLogger(Game.class.getName());

    private final Map<Side, Player> players = new EnumMap<>(Side.class);
    private final Consumer<String> output;
    private final BoardPrinter printer = new BoardPrinter();
    private final int maxTurns;
    private Board board;
    private int turns;

    /**
     * Creates a game with the default turn limit.
     *
     * @param board    the starting board; must contain both hero cars
     * @param human    the player for side A
     * @param computer the player for side B
     * @param output   receives everything shown to the user
     */
    public Game(Board board, Player human, Player computer, Consumer<String> output) {
        this(board, human, computer, output, DEFAULT_MAX_TURNS);
    }

    /**
     * Creates a game.
     *
     * @param board    the starting board; must contain both hero cars
     * @param human    the player for side A
     * @param computer the player for side B
     * @param output   receives everything shown to the user
     * @param maxTurns the most moves before the game is stopped as a draw
     * @throws IllegalArgumentException if a hero car is missing or the board is already won
     */
    public Game(Board board, Player human, Player computer, Consumer<String> output, int maxTurns) {
        if (!board.hasBothHeroes()) {
            throw new IllegalArgumentException("The board needs hero car A (you) and hero car B (computer)");
        }
        if (board.winner().isPresent()) {
            throw new IllegalArgumentException("This board is already finished");
        }
        this.board = board;
        this.players.put(Side.HUMAN, human);
        this.players.put(Side.COMPUTER, computer);
        this.output = output;
        this.maxTurns = maxTurns;
    }

    /**
     * Plays the game to the end.
     *
     * @return the winning side, or empty if the human quit, nobody could move, or the turn limit was hit
     */
    public Optional<Side> play() {
        LOG.info(() -> "Game started on a " + board.rows() + "x" + board.cols() + " board:\n"
                + BoardFormat.format(board));
        Side current = Side.HUMAN;
        while (turns < maxTurns) {
            output.accept(printer.print(board));
            if (board.possibleMoves(current).isEmpty()) {
                output.accept(name(current) + " cannot move. The game ends in a draw.");
                LOG.info(() -> "Draw: no legal moves after " + turns + " turns");
                return Optional.empty();
            }
            Optional<Move> choice = players.get(current).chooseMove(board, current);
            if (choice.isEmpty()) {
                output.accept(name(current) + " stopped the game.");
                final Side quitter = current;
                LOG.info(() -> quitter + " stopped the game after " + turns + " turns");
                return Optional.empty();
            }
            Move move = choice.get();
            if (!board.isLegal(move, current)) {
                output.accept("Illegal move " + move + ", try again.");
                LOG.warning(() -> "Rejected illegal move " + move);
                continue;
            }
            board = board.apply(move, current);
            turns++;
            final Side mover = current;
            LOG.info(() -> "Turn " + turns + ": " + mover + " moved " + move);
            output.accept(name(current) + " moved " + move);
            Optional<Side> winner = board.winner();
            if (winner.isPresent()) {
                output.accept(printer.print(board));
                output.accept(name(winner.get()) + " won in " + turns + " turns!");
                LOG.info(() -> "Winner: " + winner.get() + " after " + turns + " turns");
                return winner;
            }
            current = current.other();
        }
        output.accept("Turn limit of " + maxTurns + " reached. The game ends in a draw.");
        LOG.info(() -> "Draw: turn limit " + maxTurns + " reached");
        return Optional.empty();
    }

    /**
     * Returns the current board.
     *
     * @return the board after the last move
     */
    public Board board() {
        return board;
    }

    /**
     * Returns the number of moves made so far.
     *
     * @return the turn count
     */
    public int turns() {
        return turns;
    }

    /**
     * Returns the display name of a side.
     *
     * @param side the side
     * @return "You" or "Computer"
     */
    private static String name(Side side) {
        return side == Side.HUMAN ? "You" : "Computer";
    }
}
