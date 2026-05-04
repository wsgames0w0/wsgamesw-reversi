package reversi;

import static reversi.Reversi.*;

public class PointTransformer {
	private int rotate;
	private boolean mirror;
	
	public PointTransformer(Point first) {
		this.rotate = 0;
		this.mirror = false;
		
		if (first.equals(new Point("d3"))) {
			this.rotate = 1;
			this.mirror = true;
		}
		else if (first.equals(new Point("c4"))) {
			this.rotate = 2;
		}
		else if (first.equals(new Point("e6"))) {
			this.rotate = 3;
			this.mirror = true;
		}
	}
	
	public Point normalize(Point p) {
		Point point = this.rotatePoint(p, this.rotate);
		
		if (this.mirror) {
			point = this.mirrorPoint(point);
		}
		
		return point;
	}
	
	public Point denormalize(Point p) {
		Point point = new Point(p.x, p.y);
		
		if (this.mirror) {
			point = this.mirrorPoint(point);
		}
		
		point = this.rotatePoint(point, -this.rotate);
		
		return point;
	}
	
	private Point rotatePoint(Point p, int rotate) {
		if (rotate < 0) {
			rotate += 4;
		}
		
		Point point = new Point(p.x, p.y);
		
		if (rotate == 1) {
			point = new Point(p.y, BOARD_SIZE - p.x + 1);
		}
		else if (rotate == 2) {
			point = new Point(BOARD_SIZE - p.x + 1, BOARD_SIZE - p.y + 1);
		}
		else if (rotate == 3) {
			point = new Point(BOARD_SIZE - p.y + 1, p.x);
		}
		
		return point;
	}
	
	private Point mirrorPoint(Point p) {
		Point point = new Point(BOARD_SIZE - p.x + 1, p.y);
		
		return point;
	}
}
