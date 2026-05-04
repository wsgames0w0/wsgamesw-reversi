package reversi;

import java.util.ArrayList;
import java.util.Random;

public class BookManager {
	class Node {
		Point point;
		
		Node child;
		Node sibling;
		
		Node(Point point) {
			this.point = point;
			
			this.child = null;
			this.sibling = null;
		}
	}
	
	private static final int BOOK_SIZE = 18;
	
	private Node root;
	
	private Random random;
	
	public BookManager() {
		this.root = new Node(new Point("f5"));
		
		this.random = new Random();
		
		String [] books = this.getBooks();
		
		for (String book : books) {
			this.add(book);
		}
	}
	
	public ArrayList<Point> find(Board board) {
		ArrayList<Point> movablePos = board.getMovablePos();
		
		if (movablePos.size() == 1) {
			return movablePos;
		}
		
		if (board.getTurns() >= 5) {
			return movablePos;
		}
		
		ArrayList<Point> nextMove = new ArrayList<Point>();
		
		if (board.getTurns() == 0) {
			nextMove.add(new Point("f5"));
			
			return nextMove;
		}
		
		ArrayList<Point> history = board.getHistory();
		
		Point first = history.get(0);
		
		PointTransformer transformer = new PointTransformer(first);
		
		ArrayList<Point> normalized = new ArrayList<Point>(history.size() + 1);
		
		for (Point point : history) {
			point = transformer.normalize(point);
			normalized.add(point);
		}
		
		Node node = this.root;
		
		for (int i = 1; i < normalized.size(); i++) {
			Point point = normalized.get(i);
			node = node.child;
			
			while (node != null) {
				if (node.point.equals(point)) {
					break;
				}
				
				node = node.sibling;
			}
			
			if (node == null) {
				return movablePos;
			}
		}
		
		if (node.child == null) {
			return movablePos;
		}
		
		Point point = this.getNextMove(node);
		point = transformer.denormalize(point);
		nextMove.add(point);
		
		return nextMove;
	}
	
	private void add(String book) {
		Node node = this.root;
		
		for (int i = 2; i < book.length(); i += 2) {
			Point point = new Point("" + book.charAt(i) + book.charAt(i + 1));
			
			if (node.child == null) {
				node.child = new Node(point);
				node = node.child;
			}
			else {
				node = node.child;
				
				while (true) {
					if (node.point.equals(point)) {
						break;
					}
					
					if (node.sibling == null) {
						node.sibling = new Node(point);
						node = node.sibling;
						break;
					}
					
					node = node.sibling;
				}
			}
		}
	}
	
	private String [] getBooks() {
		String [] books = {
			"f5d6c5f4e3", // 兎定石
			"f5d6c5f4d3", // 馬定石
			"f5d6c3d3c4", // 虎定石 (1)
			"f5d6c3f4f6", // 龍定石
			"f5d6c4d3c3", // 虎定石 (2)
			"f5d6c4d3e6", // 羊定石
			"f5d6c4d3c5", // 猫定石
			"f5d6c4g5c6", // 燕定石
			"f5f6e6f4e3", // 牛定石 (1)
			"f5f6e6f4g5", // 飛び出し (1)
			"f5f6e6f4g6", // 蛇定石 (1)
			"f5f6e6f4c3", // バッファロー定石 (1)
			"f5f6e6f4g4", // 狸定石 (1)
			"f5f6e6d6c5", // 牛定石 (2)
			"f5f6e6d6e7", // 飛び出し (2)
			"f5f6e6d6f7", // 蛇定石 (2)
			"f5f6e6d6c3", // バッファロー定石 (2)
			"f5f6e6d6d7"  // 狸定石 (2)
		};
		
		return books;
	}
	
	private Point getNextMove(Node node) {
		ArrayList<Point> candidates = new ArrayList<Point>(BOOK_SIZE + 1);
		
		for (Node point = node.child; point != null; point = point.sibling) {
			candidates.add(point.point);
		}
		
		int index = this.random.nextInt(candidates.size());
		
		return candidates.get(index);
 	}
}
