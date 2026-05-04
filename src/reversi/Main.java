package reversi;

import static reversi.Reversi.*;

import java.util.ArrayList;
import java.util.Random;

public class Main {
	static class Player {
		BasePlayer p;
		double r;
		
		int totalW;
		int totalT;
		
		int [] ws;
		int [] ts;
		
		Player(BasePlayer p) {
			this.p = p;
			this.r = 1500.0;
			
			this.totalW = 0;
			this.totalT = 0;
			
			this.ws = new int [4];
			this.ts = new int [4];
			
			for (int i = 0; i < 4; i++) {
				this.ws[i] = 0;
				this.ts[i] = 0;
			}
		}
		
		void addW(int index) {
			this.ws[index]++;
			this.totalW++;
		}
		
		void addT(int index) {
			this.ts[index]++;
			this.totalT++;
		}
	}
	
	static int [][] getPermutation() {
		int [][] permu = {
			{0, 1}, {0, 2}, {0, 3},
			{1, 0}, {1, 2}, {1, 3},
			{2, 0}, {2, 1}, {2, 3},
			{3, 0}, {3, 1}, {3, 2}
		};
		
		Random random = new Random();
		
		for (int i = 0; i < permu.length; i++) {
			int index = random.nextInt(permu.length);
			
			int [] tmp = permu[index];
			permu[index] = permu[i];
			permu[i] = tmp;
		}
		
		return permu;
	}
	
	public static void main(String[] args) {
		int K = 20;
		
		Player [] ps = {
			new Player(new RandomPlayer()),
			new Player(new MonteCarloPlayer()),
			new Player(new NormalPlayer()),
			new Player(new ExpertPlayer())
		};
		
		for (int i = 1; i <= 50; i++) {
			System.out.printf(">>> %2d/50\n--\n", i);
			
			for (int [] idx : getPermutation()) {
				System.out.printf("B : %s, W : %s\n", ps[idx[0]].p.name, ps[idx[1]].p.name);
				
				Board board = new Board();
			
				while (board.isDone() == false) {
					ArrayList<Point> movablePos = board.getMovablePos();
					
					if (movablePos.isEmpty()) {
						board = board.skip();
						continue;
					}
					
					Point point;
					
					if (board.getCurrentColor() == BLACK) {
						point = ps[idx[0]].p.move(board);
					}
					else {
						point = ps[idx[1]].p.move(board);
					}
					
					board = board.move(point);
				}
				
				int black = board.count(BLACK);
				int white = board.count(WHITE);
				
				System.out.printf("B = %2d, W = %2d, ", black, white);
				
				if (black > white) {
					double W = 1.0 / (Math.pow(10, (ps[idx[0]].r - ps[idx[1]].r) / 400) + 1.0);
					ps[idx[0]].r = ps[idx[0]].r + K * W;
					ps[idx[1]].r = ps[idx[1]].r - K * W;
					ps[idx[0]].addW(idx[1]);
					ps[idx[0]].addT(idx[1]);
					ps[idx[1]].addT(idx[0]);
					
					System.out.printf("%s Win(+%5.2f)\n", ps[idx[0]].p.name, K * W);
				}
				else if (black < white) {
					double W = 1.0 / (Math.pow(10, (ps[idx[1]].r - ps[idx[0]].r) / 400) + 1.0);
					ps[idx[0]].r = ps[idx[0]].r - K * W;
					ps[idx[1]].r = ps[idx[1]].r + K * W;
					ps[idx[1]].addW(idx[0]);
					ps[idx[0]].addT(idx[1]);
					ps[idx[1]].addT(idx[0]);
					
					System.out.printf("%s Win(+%5.2f)\n", ps[idx[1]].p.name, K * W);
				}
				else {
					ps[idx[0]].addT(idx[1]);
					ps[idx[1]].addT(idx[0]);
					
					System.out.println("Draw(+0.00)");
				}
			}
			
			System.out.println("--");
			
			System.out.printf("%-16s", "Wins/Games(Rate)");
			
			for (int j = 0; j < ps.length; j++) {
				System.out.printf("|%-16s|", ps[j].p.name);
			}
			
			System.out.println();
			
			for (int j = 0; j < 16 * 5 + 2 * 4; j++) {
				System.out.print("-");
			}
			
			System.out.println();
			
			for (int j = 0; j < ps.length; j++) {
				System.out.printf("%-16s", ps[j].p.name);
				
				for (int k = 0; k < ps.length; k++) {
					System.out.print("|");
					
					if (j != k) {
						System.out.printf("%3d/%3d%9s", ps[k].ws[j], ps[k].ts[j], "");
					}
					else {
						for (int l = 0; l < 16; l++) {
							System.out.print("-");
						}
					}
					
					System.out.print("|");
				}
				
				System.out.println();
			}
			
			for (int j = 0; j < 16 * 5 + 2 * 4; j++) {
				System.out.print("-");
			}
			
			System.out.println();
			
			System.out.printf("%-16s", "Result");
			
			for (int j = 0; j < ps.length; j++) {
				System.out.printf("|%3d/%3d(%7.2f)|", ps[j].totalW, ps[j].totalT, ps[j].r);
			}
			
			System.out.println("\n--");
		}
	}
}
