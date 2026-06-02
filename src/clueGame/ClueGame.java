package clueGame;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JOptionPane;


//CLASS (ClueGame): The main class that sets up the GUI and arranges all the 
// 					panels. It also handles creating the board and
//					initializing the game.
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 4/8/24
//COLLABORATORS: NONE
//SOURCES: NONE
public class ClueGame extends JFrame {

	
	private static final int BOARD_WIDTH = 1350;
	private static final int BOARD_HEIGHT = 1350;
	private static final int CARDS_WIDTH = 150;
	private static final int CARDS_HEIGHT = 900;
	private static final int WINDOW_SIZE = 1500;
	
	public ClueGame() {
		Board board = Board.getInstance();
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		
		// sets up the default size of the board panel, but it 
		// dynamically resizes as the window resizes.
		board.setSize(BOARD_WIDTH, BOARD_HEIGHT);
		board.initialize();
		
		// board goes in the left/center
		this.add(board, BorderLayout.CENTER);
		
		// control panel goes horizontally on the bottom
		GameControlPanel controlPanel = GameControlPanel.getInstance();
		this.add(controlPanel, BorderLayout.SOUTH);
		
		// panel that shows all known cards goes on the right vertically
		CardsPanel cardsPanel = CardsPanel.getInstance();
		cardsPanel.setSize(CARDS_WIDTH, CARDS_HEIGHT);
		this.add(cardsPanel, BorderLayout.EAST);
		
		this.setSize(WINDOW_SIZE, WINDOW_SIZE);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.setVisible(true);
		this.setTitle("Clue Game");
		
		//display splash screen
		String humanPlayerName = board.getHumanPlayer().getName();
		JOptionPane.showMessageDialog(null, "You are " +humanPlayerName + ".\nCan you find the solution\nbefore the Computer players?", "Welcome to Clue", JOptionPane.INFORMATION_MESSAGE);
	}
	
	public static void main(String[] args) {
		ClueGame game = new ClueGame();
	}
}
