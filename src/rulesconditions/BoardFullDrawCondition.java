package rulesconditions;

import model.BoardView;
import model.Player;
import java.util.List;

public class BoardFullDrawCondition implements DrawCondition {

    @Override
    public boolean isDraw(BoardView board, List<Player> players) {
        return board.isFull();
    }
}
