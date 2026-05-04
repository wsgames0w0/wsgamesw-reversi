package reversi;

import static reversi.Reversi.*;

public class MidPreEvaluator extends Evaluator {
	public int evaluate(Board board) {
		int score = board.getMovablePos(BLACK).size() - board.getMovablePos(WHITE).size();
		
		return score * board.getCurrentColor();
	}
}
