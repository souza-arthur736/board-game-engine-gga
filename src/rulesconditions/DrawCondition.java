package rulesconditions;

import model.BoardView;
import model.Player;
import java.util.List;

public interface DrawCondition {
    boolean isDraw(BoardView board, List<Player> players);
}
