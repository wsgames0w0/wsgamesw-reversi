package reversi;

abstract public class BasePlayer {
	String name;
	
	public BasePlayer(String name) {
		this.name = name;
	}
	
	abstract public Point move(Board board);
}
