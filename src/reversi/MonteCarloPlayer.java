package reversi;

import static reversi.Reversi.*;

import java.util.ArrayList;
import java.util.Random;

public class MonteCarloPlayer extends BasePlayer {
	private Random random;
	
	private int simulationNum;
	
	public MonteCarloPlayer(int simulationNum) {
		super("MonteCarloPlayer");
		
		this.random = new Random();
		
		this.simulationNum = simulationNum;
	}
	
	public MonteCarloPlayer() {
		this(10);
	}
	
	public Point move(Board board) {
		ArrayList<Point> movablePos = board.getMovablePos();
		
		if (movablePos.size() == 1) {
			return movablePos.get(0);
		}
		
		int scoreMax = -Integer.MAX_VALUE;
		int index = 0;
		
		for (int i = 0; i < movablePos.size(); i++) {
			Point pos = movablePos.get(i);
			
			int score = 0;
			
			for (int j = 0; j < this.simulationNum; j++) {
				score += -this.playout(board.move(pos));
			}
			
			if (score > scoreMax) {
				scoreMax = score;
				index = i;
			}
		}
		
		Point point = movablePos.get(index);
		
		return point;
	}
	
	private int playout(Board board) {
		if (board.isDone()) {
			int black = board.count(BLACK);
			int white = board.count(WHITE);
			
			if (black > white) {
				return 1;
			}
			else if (black < white) {
				return -1;
			}
			else {
				return 0;
			}
		}
		
		ArrayList<Point> movablePos = board.getMovablePos();
		
		if (movablePos.isEmpty()) {
			return -this.playout(board.skip());
		}
		else {
			int index = this.random.nextInt(movablePos.size());
			
			Point point = movablePos.get(index);
			
			return -this.playout(board.move(point));
		}
	}
}
