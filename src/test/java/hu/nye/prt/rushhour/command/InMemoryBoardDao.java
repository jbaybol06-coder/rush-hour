package hu.nye.prt.rushhour.command;

import hu.nye.prt.rushhour.model.Board;
import hu.nye.prt.rushhour.persistence.BoardDao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * A test double for the database: keeps boards in a map.
 */
class InMemoryBoardDao implements BoardDao {

    private final Map<String, Board> boards = new TreeMap<>();

    @Override
    public void save(String name, Board board) {
        boards.put(name, board);
    }

    @Override
    public Optional<Board> findByName(String name) {
        return Optional.ofNullable(boards.get(name));
    }

    @Override
    public List<String> names() {
        return new ArrayList<>(boards.keySet());
    }
}
