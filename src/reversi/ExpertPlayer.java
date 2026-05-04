package reversi;

import static reversi.Reversi.*;

import java.util.ArrayList;

public class ExpertPlayer extends BasePlayer {
	class Move {
		Point point;
		int score;
		
		Move(Point point, int score) {
			this.point = point;
			this.score = score;
		}
	}
	
	private static final int MID_PRE_LIMIT = 2;
	private static final int MID_LIMIT = 6;
	private static final int PERFECT_PRE_LIMIT = 2;
	private static final int PERFECT_LIMIT = 10;
	
	private BookManager book;
	private Evaluator evaluator;
	
	public ExpertPlayer() {
		super("ExpertPlayer");
		
		this.book = new BookManager();
	}
	
	public Point move(Board board) {
		ArrayList<Point> movablePos = this.book.find(board);
		
		if (movablePos.size() == 1) {
			return movablePos.get(0);
		}
		
		int limit, alpha;
		
		if (board.getTurns() < MAX_TURNS - PERFECT_LIMIT) {
			limit = MID_PRE_LIMIT;
			this.evaluator = new MidPreEvaluator();
		}
		else {
			limit = PERFECT_PRE_LIMIT;
			this.evaluator = new PerfectPreEvaluator();
		}
		
		alpha = -Integer.MAX_VALUE;
		
		ArrayList<Move> moves = new ArrayList<Move>(movablePos.size() + 1);
		
		for (Point point : movablePos) {
			int score = -this.alphaBeta(board.move(point), -Integer.MAX_VALUE, -alpha, limit - 1);
			
			moves.add(new Move(point, score));
			
			if (score > alpha) {
				alpha = score;
			}
		}
		
		moves.sort((a, b) -> Integer.compare(b.score, a.score));
		
		if (board.getTurns() < MAX_TURNS - PERFECT_LIMIT) {
			limit = MID_LIMIT;
			this.evaluator = new MidEvaluator();
		}
		else {
			limit = PERFECT_LIMIT;
			this.evaluator = new PerfectEvaluator();
		}
		
		alpha = -Integer.MAX_VALUE;
		
		Point nextPoint = moves.get(0).point;
		
		for (Move m : moves) {
			int score = -this.alphaBeta(board.move(m.point), -Integer.MAX_VALUE, -alpha, limit - 1);
			
			if (score > alpha) {
				alpha = score;
				nextPoint = m.point;
			}
		}
		
		return nextPoint;
	}
	
	private int alphaBeta(Board board, int alpha, int beta, int limit) {
		if (limit == 0 || board.isDone()) {
			return this.evaluator.evaluate(board);
		}
		
		ArrayList<Point> movablePos = board.getMovablePos();
		
		if (movablePos.isEmpty()) {
			int score = -this.alphaBeta(board.skip(), -beta, -alpha, limit);
			
			if (score > alpha) {
				alpha = score;
			}
		}
		
		for (Point point : movablePos) {
			int score = -this.alphaBeta(board.move(point), -beta, -alpha, limit - 1);
			
			if (score > alpha) {
				alpha = score;
			}
			
			if (alpha >= beta) {
				return alpha;
			}
		}
		
		return alpha;
	}
}
