package main;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.concurrent.TimeUnit;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import frontend.Gameboard;

public class Main {


	
	public static void main (String[] args) {
		JFrame frame = new JFrame();
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
		frame.setResizable(false);
		JPanel contentPane = new JPanel();
		contentPane.setBorder(BorderFactory.createEtchedBorder());
		frame.setContentPane(contentPane);


//		create components
		JLabel label1 = new JLabel("placeholder");
		label1.setBorder(BorderFactory.createDashedBorder(null));
		JLabel label2 = new JLabel("placeholder");
		label2.setBorder(BorderFactory.createDashedBorder(null));
		Gameboard gameboard = new Gameboard();
		
//		setup layout
		
		GridBagLayout layout = new GridBagLayout();
		GridBagConstraints sides = new GridBagConstraints();
		GridBagConstraints board = new GridBagConstraints();
		sides.weightx = 0.2;
		board.weightx = 0.6;
		board.weighty = 1;
		sides.weighty = 1;
		sides.gridx = GridBagConstraints.RELATIVE;
		board.gridx = GridBagConstraints.RELATIVE;
		sides.fill = GridBagConstraints.BOTH;
		board.fill = GridBagConstraints.BOTH;
		contentPane.setLayout(layout);
		
//		add componentd
		contentPane.add(label1,sides);
		contentPane.add(gameboard, board);
		contentPane.add(label2, sides);

		
		
		
		frame.validate();
		frame.setVisible(true);
	}
	
}
