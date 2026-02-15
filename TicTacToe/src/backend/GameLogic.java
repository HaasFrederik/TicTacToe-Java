package backend;

import java.awt.Dimension;
import java.awt.Point;
import java.util.Arrays;
import java.util.List;

import frontend.Gameboard;

public class GameLogic {

	public static int[][] boardRepresentation = new int[][] { { 0, 0, 0 }, { 0, 0, 0 }, { 0, 0, 0 } };

	private static boolean isRunning = true;
	private static int moveCounter = 0;

	public static Point[] winningLine;
	public static boolean drawFlag = false;
	public static int winnerFlag = 0;

	private static final List<Point[]> winningLines = Arrays.asList(new Point[][] {
//		columns	
			new Point[] { new Point(0, 0), new Point(0, 1), new Point(0, 2) },
			new Point[] { new Point(1, 0), new Point(1, 1), new Point(1, 2) },
			new Point[] { new Point(2, 0), new Point(2, 1), new Point(2, 2) },
//		rows
			new Point[] { new Point(0, 0), new Point(1, 0), new Point(2, 0) },
			new Point[] { new Point(0, 1), new Point(1, 1), new Point(2, 1) },
			new Point[] { new Point(0, 2), new Point(1, 2), new Point(2, 2) },
//		diagonals
			new Point[] { new Point(0, 0), new Point(1, 1), new Point(2, 2) },
			new Point[] { new Point(0, 2), new Point(1, 1), new Point(2, 0) } });

	// 1 for player 1, -1 for player two
	private static int turnFlag = 1;

	public static void doGameloop(Point field, Gameboard board) {
//		evaluate legality of move
//		if legal:
//			write move to data -> boardRepresentation
//			draw move on gameboard
//			evaluate game end condition
//			if win :
//				announce win and show on gameboard
//			else if draw:
//				announce draw
//			else :
//				flip turn flag
//		else :
//			ignore move
		if (isRunning) {
			if (evaluateMoveLegality(field)) {
				boardRepresentation[field.x][field.y] = turnFlag;
				moveCounter++;
				board.repaint();
				int stateFlag = evaluateGamestate();
				switch (stateFlag) {
				case 0:
//					game is ongoing
					turnFlag *= -1;

					break;
				case 1:
					winnerFlag = 1;
					isRunning = false;
					break;
				case -1:
					winnerFlag = -1;
					isRunning = false;
					break;
				case 2:
//					draw
					drawFlag = true;
					isRunning = false;
					break;
				}
			}

		}

	}

	private static boolean evaluateMoveLegality(Point field) {
		return fieldValue(field) == 0;
	}

//	returns 0 if ongoing; 1 if player 1 won; -1 if player2 won; 2 if draw
	private static int evaluateGamestate() {
		int winFlag = evaluateWin();
		if (winFlag == 0 && moveCounter == 9)
			return 2;
		else
			return winFlag;
	}

//	returns 0 if no win; 1 for player1; -1 player2
	private static int evaluateWin() {
		for (Point[] line : winningLines) {
			if (fieldValue(line[0]) == fieldValue(line[1]) && fieldValue(line[1]) == fieldValue(line[2])) {
				if (fieldValue(line[0]) != 0) {
					winningLine = line;
					return fieldValue(line[0]);
				}
			}
		}
		return 0;
	}

	private static int fieldValue(Point field) {
		return boardRepresentation[field.x][field.y];
	}

	public static void resetGameLogic() {
		for (int x = 0; x < 3; x++) {
			for (int y = 0; y < 3; y++) {
				boardRepresentation[x][y] = 0;
			}
		}
		isRunning = true;
		moveCounter = 0;
		winningLine = null;
		drawFlag = false;
		winnerFlag = 0;
		turnFlag = 1;
	}
	
}
