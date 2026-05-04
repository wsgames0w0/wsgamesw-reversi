package reversi;

import static reversi.Board.*;
import static reversi.Reversi.*;

public class MidEvaluator extends Evaluator {
	class Corner {
		int stable;
		int moveC;
		int moveX;
		
		Corner() {
			this.stable = 0;
			this.moveC = 0;
			this.moveX = 0;
		}
	}
	
	class Edge {
		int wing;
		int block;
		int mountain;
		
		Edge() {
			this.wing = 0;
			this.block = 0;
			this.mountain = 0;
		}
	}
	
	private static final int MOVABLE_W = 10;
	private static final int LIBERTY_W = -1;
	private static final int STABLE_W = 100;
	private static final int MOVE_C_W = -300;
	private static final int MOVE_X_W = -500;
	private static final int WING_W = -90;
	private static final int BLOCK_W = -50;
	private static final int MOUNTAIN_W = -10;
	
	private static final Point [][] CORNER_DXY = {
		{new Point("a1"), new Point( 1, 0), new Point(0,  1), new Point( 1,  1)},
		{new Point("a8"), new Point( 1, 0), new Point(0, -1), new Point( 1, -1)},
		{new Point("h1"), new Point(-1, 0), new Point(0,  1), new Point(-1,  1)},
		{new Point("h8"), new Point(-1, 0), new Point(0, -1), new Point(-1, -1)}
	};
	
	public int evaluate(Board board) {
		int color = board.getCurrentColor();
		
		if (board.count(color) == 0) {
			return -Integer.MAX_VALUE;
		}
		
		if (board.count(-color) == 0) {
			return Integer.MAX_VALUE;
		}
		
		int movable = board.getMovablePos(BLACK).size() - board.getMovablePos(WHITE).size();
		int liberty = this.countLiberty(board, BLACK) - this.countLiberty(board, WHITE);
		
		Corner blackCorner = this.checkCorner(board, BLACK);
		Corner whiteCorner = this.checkCorner(board, WHITE);
		
		int stable = blackCorner.stable - whiteCorner.stable;
		int moveC = blackCorner.moveC - whiteCorner.moveC;
		int moveX = blackCorner.moveX - whiteCorner.moveX;
		
		int [][] lines = this.getLine(board);
		
		Edge blackEdge = this.checkEdge(lines, BLACK);
		Edge whiteEdge = this.checkEdge(lines, WHITE);
		
		int wing = blackEdge.wing - whiteEdge.wing;
		int block = blackEdge.block - whiteEdge.block;
		int mountain = blackEdge.mountain - whiteEdge.mountain;
		
		int score = 0;
		
		score += movable * MOVABLE_W;
		score += liberty * LIBERTY_W;
		score += stable * STABLE_W;
		score += moveC * MOVE_C_W;
		score += moveX * MOVE_X_W;
		score += wing * WING_W;
		score += block * BLOCK_W;
		score += mountain * MOUNTAIN_W;
		
		score *= color;
		
		return score;
	}
	
	private int countLiberty(Board board, int color) {
		int score = board.count(color) * DXY.length;
		
		for (int y = 1; y <= BOARD_SIZE; y++) {
			for (int x = 1; x <= BOARD_SIZE; x++) {
				Point point = new Point(x, y);
				
				if (board.getColor(point) == color) {
					score -= board.getLiberty(point);
				}
			}
		}
		
		return score;
	}
	
	private Corner checkCorner(Board board, int color) {
		Corner corner = new Corner();
		
		boolean [][] checkpoint = new boolean [BOARD_SIZE + 2][BOARD_SIZE + 2];
		
		for (int y = 0; y < BOARD_SIZE + 2; y++) {
			for (int x = 0; x < BOARD_SIZE + 2; x++) {
				checkpoint[y][x] = false;
			}
		}
		
		for (Point [] point : CORNER_DXY) {
			Point p0 = point[0];
			
			if (board.getColor(p0) == color) {
				corner.stable++;
				checkpoint[p0.y][p0.x] = true;
				
				for (int j = 1; j < 3; j++) {
					p0 = point[0];
					
					while (true) {
						p0 = p0.add(point[j]);
						
						if (board.getColor(p0) == color && checkpoint[p0.y][p0.x] == false) {
							corner.stable++;
							checkpoint[p0.y][p0.x] = true;
						}
						else {
							break;
						}
					}
				}
			}
			else if (board.getColor(p0) == EMPTY) {
				for (int j = 1; j < 3; j++) {
					Point p1 = p0.add(point[j]);
					Point p2 = p1.add(point[j]);
					
					if (board.getColor(p1) == color && board.getColor(p2) == EMPTY) {
						corner.moveC++;
					}
				}
				
				if (board.getColor(p0.add(point[3])) == color) {
					corner.moveX++;
				}
			}
		}
		
		return corner;
	}
	
	private int [][] getLine(Board board) {
		int [][] lines = new int [4][BOARD_SIZE];
		
		for (int y = 1; y <= BOARD_SIZE; y++) {
			lines[0][y - 1] = board.getColor(new Point(1, y));
			lines[1][y - 1] = board.getColor(new Point(BOARD_SIZE, y));
		}
		
		for (int x = 1; x <= BOARD_SIZE; x++) {
			lines[2][x - 1] = board.getColor(new Point(x, 1));
			lines[3][x - 1] = board.getColor(new Point(x, BOARD_SIZE));
		}
		
		return lines;
	}
	
	private Edge checkEdge(int [][] lines, int color) {
		Edge edge = new Edge();
		
		for (int [] line : lines) {
			if (line[0] != EMPTY || line[7] != EMPTY) {
				continue;
			}
			
			boolean checkpoint = true;
			
			for (int j = 2; j < 6; j++) {
				if (line[j] != color) {
					checkpoint = false;
					break;
				}
			}
			
			if (checkpoint) {
				if (line[1] == EMPTY && line[6] == EMPTY) {
					edge.block++;
				}
				else if (line[1] == color && line[6] == EMPTY) {
					edge.wing++;
				}
				else if (line[1] == EMPTY && line[6] == color) {
					edge.wing++;
				}
				else if (line[1] == color && line[6] == color) {
					edge.mountain++;
				}
			}
		}
		
		return edge;
	}
}
