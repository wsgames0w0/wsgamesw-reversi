package reversi;

import java.util.ArrayList;

public class NormalPlayer extends BasePlayer {
	private Evaluator evaluator;
	
	public NormalPlayer() {
		super("NormalPlayer");
		
		this.evaluator = new MidEvaluator();
	}
	
	public Point move(Board board) {
		ArrayList<Point> movablePos = board.getMovablePos();
		
		if (movablePos.size() == 1) {
			return movablePos.get(0);
		}
		
		int scoreMax = -Integer.MAX_VALUE;
		Point nextPoint = movablePos.get(0);
		
		for (Point point : movablePos) {
			int score = -this.evaluator.evaluate(board.move(point));
			
			if (score > scoreMax) {
				scoreMax = score;
				nextPoint = point;
			}
		}
		
		return nextPoint;
	}
}
