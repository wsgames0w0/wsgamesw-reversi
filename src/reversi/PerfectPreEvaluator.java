package reversi;

import static reversi.Reversi.*;

public class PerfectPreEvaluator extends Evaluator {
	private static final Point [][] AREA_DXY = {
		{new Point("a1"), new Point( 1,  1)},
		{new Point("a8"), new Point( 1, -1)},
		{new Point("h1"), new Point(-1,  1)},
		{new Point("h8"), new Point(-1, -1)}
	};
	
	public int evaluate(Board board) {
		int score = 0;
		
		for (Point [] point : AREA_DXY) {
			int empty = 0;
			
			int dx = point[1].x;
			int dy = point[1].y;
			
			for (int i = 0; i < 4; i++) {
				int y = point[0].y + i * dy;
				
				for (int j = 0; j < 4; j++) {
					int x = point[0].x + i * dx;
					
					if (board.getColor(new Point(x, y)) == EMPTY) {
						empty++;
					}
				}
			}
			
			if (empty % 2 == 1) {
				score++;
			}
		}
		
		return score * board.getCurrentColor();
	}
}
