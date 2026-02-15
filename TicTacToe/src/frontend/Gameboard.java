package frontend;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Ellipse2D.Double;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.util.concurrent.TimeUnit;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import backend.GameLogic;

public class Gameboard extends JPanel {
	
	public Dimension drawnSize;
	public Dimension fieldSize;
	public int fieldCenterDistance;
	public int insetX;
	public int insetY;
	
	public Gameboard() {
		super();
		setBorder(BorderFactory.createLineBorder(Color.BLACK));
//		setPreferredSize(new Dimension(200,200));
//		setMinimumSize(new Dimension(100,100));
//		setMaximumSize(new Dimension(800,800));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent click) {
//				click position relative to Panel not window
				Point clickPosition = new Point(click.getX(), click.getY());
				Point field = translateClickPositionToField(clickPosition);
				if (field != null) {
					GameLogic.doGameloop(field, (Gameboard) click.getSource());
				}
				
			}
		});
	}
	
	@Override
	protected void paintComponent(Graphics g) {
		// TODO Auto-generated method stub
		super.paintComponent(g);
//		setup drawing
		Graphics2D g2 = (Graphics2D) g;
		g2.setStroke(new BasicStroke(2));
		
		drawBoard(g2);		
		paintMoves(g2);
		
		showGamestate(g2);
	}
	
	private void drawBoard(Graphics2D g2) {
		int centerX = getWidth()/2;
		int centerY = getHeight()/2;
		
//		draw gameboard
		int squareSide;
		if (getWidth() > getHeight()) {
			squareSide = getHeight()-50;
		} else squareSide = getWidth()-50;
//		make squareside divisible by 6 to avoid rounding errors
		squareSide -= squareSide % 6;
		insetX = (getWidth() - squareSide) / 2;
		insetY = (getHeight() -squareSide) / 2;
		drawnSize = new Dimension(squareSide,squareSide);
		fieldCenterDistance = squareSide/3;
		fieldSize= new Dimension(squareSide/3-20,squareSide/3-20);
		int top = centerY - squareSide/2;
		int bottom = centerY + squareSide/2;
		int left = centerX - squareSide/2;
		int right = centerX + squareSide/2;
		int offset = squareSide/6;
		
		int height = getHeight();
		int width = getWidth();
		
//		oblique lines
		g2.drawLine(left, top, 0, 0);
		g2.drawLine(left, bottom, 0, height);
		g2.drawLine(right, top, width, 0);
		g2.drawLine(right, bottom, width, height);
		g2.drawLine(left, centerY-offset, 0, height/3);
		g2.drawLine(left, centerY+offset, 0, height/3*2);
		g2.drawLine(right, centerY-offset, width, height/3);
		g2.drawLine(right, centerY+offset, width, height/3*2);
		g2.drawLine(centerX-offset, top, width/3, 0);
		g2.drawLine(centerX+offset, top, width/3*2, 0);
		g2.drawLine(centerX-offset, bottom, width/3, height);
		g2.drawLine(centerX+offset, bottom, width/3*2, height);
		
//		board
		g2.drawLine(centerX-offset,top,centerX-offset,bottom);
		g2.drawLine(centerX+offset, top, centerX+offset, bottom);
		g2.drawLine(left, centerY-offset, right, centerY-offset);
		g2.drawLine(left, centerY+offset, right, centerY+offset);
		g2.drawLine(left, top, right, top);
		g2.drawLine(left, top, left, bottom);
		g2.drawLine(left, bottom, right, bottom);
		g2.drawLine(right, top, right, bottom);
	}
	
	private Point translateClickPositionToField(Point clickPosition) {
		int x;
		int y;
		int clickX = clickPosition.x;
		int clickY = clickPosition.y;
//		determine x coordinate
		if (insetX < clickX && clickX < fieldCenterDistance + insetX) {
			x = 0;
		} else if (fieldCenterDistance + insetX < clickX && clickX < 2 * fieldCenterDistance + insetX) {
			x = 1;
		} else if (2*fieldCenterDistance + insetX < clickX && clickX < 3 * fieldCenterDistance + insetX){
			x = 2;
		} else return null;
//		determine y coordinate
		if (insetY < clickY && clickY < fieldCenterDistance + insetY) {
			y = 0;
		} else if (fieldCenterDistance + insetY < clickY && clickY < 2*fieldCenterDistance + insetY) {
			y = 1;
		} else if (2*fieldCenterDistance + insetY < clickY && clickY < 3 * fieldCenterDistance + insetY){
			y = 2;
		} else return null;
		return new Point(x,y);
	}
	
	private Point getFieldCenter(Point field) {
		int topLeftCornerX = (getWidth()-drawnSize.width)/2;
		int topLeftCornerY= (getHeight()-drawnSize.width)/2;
		int topLeftCenterX = topLeftCornerX + fieldCenterDistance/2;
		int topLeftCenterY = topLeftCornerY + fieldCenterDistance/2;
		return new Point(topLeftCenterX + field.x * fieldCenterDistance, topLeftCenterY + field.y * fieldCenterDistance);
	}
	
	private void paintMoves(Graphics2D g2) {
		for (int x = 0; x < 3; x++) {
			for (int y = 0; y < 3; y++) {
				int playerFlag = GameLogic.boardRepresentation[x][y];
//				Point fieldCenter = getFieldCenter(new Point(x,y));
//				player1 uses x, player2 uses o
				switch(playerFlag) {
				case 0:
					break;
				case 1:
					paintCross(new Point(x,y), g2);
					break;
				case -1:
					paintCircle(new Point(x,y), g2);
					break;
				}
			}
		}
	}
	
	private void paintCircle(Point field, Graphics2D g2) {
		Point fieldCenter = getFieldCenter(field);
		g2.setColor(Color.RED);
		int topLeftX = fieldCenter.x - fieldCenterDistance/2 + 10;
		int topLeftY = fieldCenter.y - fieldCenterDistance/2 + 10;
		Shape circle = new Ellipse2D.Double(topLeftX, topLeftY, fieldCenterDistance - 20, fieldCenterDistance - 20);
		g2.draw(circle);
	}
	
	private void paintCross(Point field, Graphics2D g2) {
		Point fieldCenter = getFieldCenter(field);
		g2.setColor(Color.BLUE);
		int x = fieldCenter.x;
		int y = fieldCenter.y;
		int offset = fieldCenterDistance/2-10;
		g2.drawLine(x-offset, y-offset, x+offset, y+offset);
		g2.drawLine(x-offset, y+offset, x+offset, y-offset);
	}
	
	private void showGamestate(Graphics2D g2) {
		if (GameLogic.winnerFlag != 0) {
			paintWinningLine(g2);
			displayGameEndDialog();
		} else if (GameLogic.drawFlag) {
			displayGameEndDialog();
		}
	}
	
	private void paintWinningLine(Graphics2D g2) {
		g2.setStroke(new BasicStroke(4));
		Point startField = GameLogic.winningLine[0];
		Point endField = GameLogic.winningLine[2];
		double offset = Math.sqrt(2)/2 * fieldCenterDistance - fieldCenterDistance/5;
		int startX = getFieldCenter(startField).x;
		int startY = getFieldCenter(startField).y;
		int endX = getFieldCenter(endField).x;
		int endY = getFieldCenter(endField).y;
//		rows
		if (startField.y == endField.y) {
			startX -= offset;
			endX += offset;
		}
//		columns
		else if (startField.x == endField.x) {
			startY -= offset;
			endY += offset ;
		}
//		diagonals
		else {
//			is 1 for top-left to bottom right; -1 for top-right to bottom-left
			int directionalFactor;
			if (startField.x == startField.y) directionalFactor= 1;
			else directionalFactor = -1;
			startX -= offset;
			endX += offset;
			startY -= directionalFactor * offset;
			endY += directionalFactor * offset;
		}
		g2.setColor(Color.GREEN);
		g2.drawLine(startX, startY, endX, endY);
		g2.setColor(Color.BLACK);
		g2.setStroke(new BasicStroke(2));
	}
	
	private void displayGameEndDialog() {
		JDialog gameEndDialog = new JDialog();
		gameEndDialog.setLocation(getFieldCenter(new Point(2,1)));
		gameEndDialog.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		JButton againButton = new JButton("Nochmal!");
		againButton.addActionListener(l -> {
			GameLogic.resetGameLogic();
			gameEndDialog.dispose();
			this.repaint();
		});
		
		String winMessage;
		if (GameLogic.drawFlag) winMessage = "Unentschieden";
		else if (GameLogic.winnerFlag == 1) winMessage = "Spieler 1 gewinnt";
		else winMessage = "Spieler 2 gewinnt";
		gameEndDialog.add(new JLabel(winMessage), BorderLayout.CENTER);
		gameEndDialog.add(againButton, BorderLayout.SOUTH);
		gameEndDialog.validate();
		gameEndDialog.pack();
		gameEndDialog.setVisible(true);
		
	}
	
}
