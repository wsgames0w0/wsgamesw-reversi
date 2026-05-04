package reversi;

public class Point {
	public int x;
	public int y;
	
	public Point(int x, int y) {
		this.x = x;
		this.y = y;
	}
	
	public Point(String coord) {
		this.x = (int)coord.charAt(0) - (int)'a' + 1;
		this.y = (int)coord.charAt(1) - (int)'1' + 1;
	}
	
	public Point add(Point other) {
		return new Point(this.x + other.x, this.y + other.y);
	}
	
	public boolean equals(Point other) {
		return this.x == other.x && this.y == other.y;
	}
	
	public String toString() {
		return "" + (char)((int)'a' + this.x - 1) + (char)((int)'1' + this.y - 1);
	}
}
