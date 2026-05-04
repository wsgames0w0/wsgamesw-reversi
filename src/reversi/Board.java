package reversi;

import static reversi.Reversi.*;

import java.util.ArrayList;

public class Board {
	public static final Point [] DXY = {
		new Point(-1, -1), new Point( 0, -1), new Point( 1, -1),
		new Point(-1,  0),                    new Point( 1,  0),
		new Point(-1,  1), new Point( 0,  1), new Point( 1,  1)
	};
	
	private int [][] state = new int [BOARD_SIZE + 2][BOARD_SIZE + 2];
	
	private int currentColor;
	private int turns;
	
	private PieceCounter pieces;
	
	private ArrayList<Point> history;
	
	@SuppressWarnings("unchecked")
	private ArrayList<Point> [][] movableDir = new ArrayList [BOARD_SIZE][BOARD_SIZE];
	private ArrayList<Point> movablePos;
	
	private int [][] liberty = new int [BOARD_SIZE + 2][BOARD_SIZE + 2];
	
	public Board() {
		this.init();
	}
	
	public void init() {
		for (int y = 1; y <= BOARD_SIZE; y++) {
			for (int x = 1; x <= BOARD_SIZE; x++) {
				this.state[y][x] = EMPTY;
			}
		}
		
		for (int i = 0; i < BOARD_SIZE + 2; i++) {
			this.state[i][0] = WALL;
			this.state[i][BOARD_SIZE + 1] = WALL;
			this.state[0][i] = WALL;
			this.state[BOARD_SIZE + 1][i] = WALL;
		}
		
		this.state[4][5] = BLACK;
		this.state[5][4] = BLACK;
		this.state[4][4] = WHITE;
		this.state[5][5] = WHITE;
		
		this.currentColor = BLACK;
		this.turns = 0;
		
		this.pieces = new PieceCounter(2, 2, BOARD_SIZE * BOARD_SIZE - 4);
		
		this.history = new ArrayList<Point>(MAX_TURNS + 1);
		
		for (int y = 0; y < BOARD_SIZE + 2; y++) {
			for (int x = 0; x < BOARD_SIZE + 2; x++) {
				this.liberty[y][x] = 0;
			}
		}
		
		this.checkMovablePos();
	}
	
	public void show() {
		for (int y = 1; y <= BOARD_SIZE; y++) {
			for (int x = 1; x <= BOARD_SIZE; x++) {
				Point point = new Point(x, y);
				
				if (this.getColor(point) == BLACK) {
					System.out.print("●");
				}
				else if (this.getColor(point) == WHITE) {
					System.out.print("○");
				}
				else {
					System.out.print("  ");
				}
			}
			
			System.out.println();
		}
	}
	
	public int count(int color) {
		return this.pieces.get(color);
	}
	
	public int getColor(Point point) {
		return this.state[point.y][point.x];
	}
	
	public int getCurrentColor() {
		return this.currentColor;
	}
	
	public int getTurns() {
		return this.turns;
	}
	
	@SuppressWarnings("unchecked")
	public ArrayList<Point> getHistory() {
		return (ArrayList<Point>)this.history.clone();
	}
	
	public int getLiberty(Point point) {
		return this.liberty[point.y][point.x];
	}
	
	public ArrayList<Point> checkMovableDir(Point point, int color) {
		ArrayList<Point> direction = new ArrayList<Point>(DXY.length + 1);
		
		if (this.getColor(point) != EMPTY) {
			return direction;
		}
		
		for (Point dxy : DXY) {
			Point p = point.add(dxy);
			
			if (this.getColor(p) == -color) {
				p = p.add(dxy);
				
				while (this.getColor(p) == -color) {
					p = p.add(dxy);
				}
				
				if (this.getColor(p) == color) {
					direction.add(dxy);
				}
			}
		}
		
		return direction;
	}
	
	public ArrayList<Point> checkMovableDir(Point point) {
		return this.checkMovableDir(point, this.currentColor);
	}
	
	@SuppressWarnings("unchecked")
	public ArrayList<Point> getDirection(Point point) {
		return (ArrayList<Point>)this.movableDir[point.y - 1][point.x - 1].clone();
	}
	
	public void checkMovablePos() {
		this.movablePos = new ArrayList<Point>(MAX_TURNS + 1);
		
		for (int y = 1; y <= BOARD_SIZE; y++) {
			for (int x = 1; x <= BOARD_SIZE; x++) {
				Point point = new Point(x, y);
				
				ArrayList<Point> direction = this.checkMovableDir(point);
				
				if (direction.isEmpty() == false) {
					this.movablePos.add(point);
				}
				
				this.movableDir[point.y - 1][point.x - 1] = direction;
			}
		}
	}
	
	@SuppressWarnings("unchecked")
	public ArrayList<Point> getMovablePos() {
		return (ArrayList<Point>)this.movablePos.clone();
	}
	
	public ArrayList<Point> getMovablePos(int color) {
		if (color == this.currentColor) {
			return this.getMovablePos();
		}
		else {
			ArrayList<Point> movablePos = new ArrayList<Point>(MAX_TURNS + 1);
			
			for (int y = 1; y <= BOARD_SIZE; y++) {
				for (int x = 1; x <= BOARD_SIZE; x++) {
					Point point = new Point(x, y);
					
					ArrayList<Point> direction = this.checkMovableDir(point, -this.currentColor);
					
					if (direction.isEmpty() == false) {
						movablePos.add(point);
					}
				}
			}
			
			return movablePos;
		}
	}
	
	public boolean isDone() {
		if (this.getTurns() == MAX_TURNS) {
			return true;
		}
		
		if (this.getMovablePos().isEmpty() == false) {
			return false;
		}
		
		for (int y = 1; y <= BOARD_SIZE; y++) {
			for (int x = 1; x <= BOARD_SIZE; x++) {
				if (this.checkMovableDir(new Point(x, y), -this.currentColor).isEmpty() == false) {
					return false;
				}
			}
		}
		
		return true;
	}
	
	public Board copy() {
		Board boardCopy = new Board();
		
		for (int y = 0; y < BOARD_SIZE + 2; y++) {
			for (int x = 0; x < BOARD_SIZE + 2; x++) {
				boardCopy.state[y][x] = this.getColor(new Point(x, y));
			}
		}
		
		boardCopy.currentColor = this.getCurrentColor();
		boardCopy.turns = this.getTurns();
		
		boardCopy.pieces = this.pieces.copy();
		
		boardCopy.history = this.getHistory();
		
		for (int y = 0; y < BOARD_SIZE; y++) {
			for (int x = 0; x < BOARD_SIZE; x++) {
				boardCopy.movableDir[y][x] = this.getDirection(new Point(x + 1, y + 1));
			}
		}
		
		boardCopy.movablePos = this.getMovablePos();
		
		for (int y = 0; y < BOARD_SIZE + 2; y++) {
			for (int x = 0; x < BOARD_SIZE + 2; x++) {
				boardCopy.liberty[y][x] = this.getLiberty(new Point(x, y));
			}
		}
		
		return boardCopy;
	}
	
	public Board move(Point point) {
		Board boardCopy = this.copy();
		
		ArrayList<Point> direction = this.getDirection(point);
		
		int color = this.getCurrentColor();
		
		boardCopy.state[point.y][point.x] = color;
		
		int diff = 1;
		
		for (Point dxy : direction) {
			Point p = point.add(dxy);
			
			while (boardCopy.getColor(p) == -color) {
				boardCopy.state[p.y][p.x] = color;
				diff++;
				p = p.add(dxy);
			}
		}
		
		boardCopy.pieces.add(color, diff);
		boardCopy.pieces.sub(-color, diff - 1);
		boardCopy.pieces.sub(EMPTY, 1);
		
		boardCopy.currentColor = -color;
		boardCopy.turns++;
		
		boardCopy.history.add(point);
		
		for (Point dxy : DXY) {
			Point p = point.add(dxy);
			
			boardCopy.liberty[p.y][p.x]++;
		}
		
		boardCopy.checkMovablePos();
		
		return boardCopy;
	}
	
	public Board skip() {
		Board boardCopy = this.copy();
		
		boardCopy.currentColor = -this.currentColor;
		
		boardCopy.checkMovablePos();
		
		return boardCopy;
	}
}
