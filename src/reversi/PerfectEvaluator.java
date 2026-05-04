package reversi;

import static reversi.Reversi.*;

public class PerfectEvaluator extends Evaluator {
	public int evaluate(Board board) {
		int score = board.count(BLACK) - board.count(WHITE);
		
		return score * board.getCurrentColor();
	}
}
