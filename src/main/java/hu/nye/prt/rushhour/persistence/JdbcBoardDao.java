package hu.nye.prt.rushhour.persistence;

import hu.nye.prt.rushhour.io.BoardFormat;
import hu.nye.prt.rushhour.model.Board;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Stores boards in a relational database through JDBC. Each board is one row of table
 * {@code boards}: its name, size and layout text in {@link BoardFormat}.
 * All queries use PreparedStatement, so a board name can never inject SQL.
 */
public class JdbcBoardDao implements BoardDao {

    private static final Logger LOG = Logger.getLogger(JdbcBoardDao.class.getName());

    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS boards ("
            + "name TEXT PRIMARY KEY, "
            + "rows INTEGER NOT NULL, "
            + "cols INTEGER NOT NULL, "
            + "layout TEXT NOT NULL)";
    private static final String UPSERT = "INSERT OR REPLACE INTO boards(name, rows, cols, layout) VALUES (?, ?, ?, ?)";
    private static final String SELECT_ONE = "SELECT layout FROM boards WHERE name = ?";
    private static final String SELECT_NAMES = "SELECT name FROM boards ORDER BY name";

    private final String url;

    /**
     * Connects to the database and creates the table if it does not exist yet.
     *
     * @param url the JDBC URL, for example "jdbc:sqlite:rushhour.db"
     * @throws PersistenceException if the database cannot be opened
     */
    public JdbcBoardDao(String url) {
        this.url = url;
        try (Connection connection = connect(); Statement statement = connection.createStatement()) {
            statement.executeUpdate(CREATE_TABLE);
        } catch (SQLException e) {
            throw new PersistenceException("Cannot open database " + url, e);
        }
    }

    /**
     * Saves a board, replacing a board with the same name.
     *
     * @param name the board name
     * @param board the board
     * @throws PersistenceException if the database write fails
     */
    @Override
    public void save(String name, Board board) {
        try (Connection connection = connect(); PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setString(1, name);
            statement.setInt(2, board.rows());
            statement.setInt(3, board.cols());
            statement.setString(4, BoardFormat.format(board));
            statement.executeUpdate();
            LOG.info(() -> "Saved board '" + name + "'");
        } catch (SQLException e) {
            throw new PersistenceException("Cannot save board " + name, e);
        }
    }

    /**
     * Loads a board by name.
     *
     * @param name the board name
     * @return the board, or empty if no board has that name
     * @throws PersistenceException if the database read fails
     */
    @Override
    public Optional<Board> findByName(String name) {
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_ONE)) {
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(BoardFormat.parse(result.getString("layout")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenceException("Cannot load board " + name, e);
        }
    }

    /**
     * Lists the names of all saved boards.
     *
     * @return the names in alphabetical order
     * @throws PersistenceException if the database read fails
     */
    @Override
    public List<String> names() {
        List<String> names = new ArrayList<>();
        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(SELECT_NAMES);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                names.add(result.getString("name"));
            }
            return names;
        } catch (SQLException e) {
            throw new PersistenceException("Cannot list boards", e);
        }
    }

    /**
     * Opens a new connection to the database.
     *
     * @return the connection; the caller closes it
     * @throws SQLException if the connection fails
     */
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }
}
