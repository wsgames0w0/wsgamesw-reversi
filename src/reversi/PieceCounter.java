package reversi;

import static reversi.Reversi.*;

public class PieceCounter {
	private int [] pieces = new int [3];
	
	public PieceCounter(int black, int white, int empty) {
		this.pieces[BLACK + 1] = black;
		this.pieces[WHITE + 1] = white;
		this.pieces[EMPTY + 1] = empty;
	}
	
	public void add(int color, int num) {
		this.pieces[color + 1] += num;
	}
	
	public void sub(int color, int num) {
		this.pieces[color + 1] -= num;
	}
	
	public int get(int color) {
		return this.pieces[color + 1];
	}
	
	public PieceCounter copy() {
		return new PieceCounter(this.get(BLACK), this.get(WHITE), this.get(EMPTY));
	}
}
