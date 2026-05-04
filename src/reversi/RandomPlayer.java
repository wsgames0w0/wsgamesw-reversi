package reversi;

import java.util.ArrayList;
import java.util.Random;

public class RandomPlayer extends BasePlayer {
	private Random random;
	
	public RandomPlayer() {
		super("RandomPlayer");
		
		this.random = new Random();
	}
	
	public Point move(Board board) {
		ArrayList<Point> movablePos = board.getMovablePos();
		
		int index = random.nextInt(movablePos.size());
		
		Point point = movablePos.get(index);
		
		return point;
	}
}
