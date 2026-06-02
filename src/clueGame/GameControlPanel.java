package clueGame;

import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

//CLASS (GameControlPanel): Creates the control panel for the clue GUI
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 4/3/24
//COLLABORATORS: NONE
//SOURCES: Stack Overflow, GeeksForGeeks
public class GameControlPanel extends JPanel {

	private JTextField playerName;
	private JTextField guessText;
	private JTextField guessResultText;
	private JTextField rollNumber;
	private JPanel topRow;
	private JPanel bottomRow;
	private Board board;
	private static final int WIDTH = 900;
	private static final int HEIGHT = 180;
	public boolean canMakeAccusation;
	
	private static GameControlPanel theInstance = new GameControlPanel();
	
	/**
	 * Constructor for the panel, it does 90% of the work
	 */
	private GameControlPanel()  {
		// setup the instance variables
		this.playerName = new JTextField();
		this.guessText = new JTextField();
		this.guessResultText = new JTextField();
		this.rollNumber = new JTextField();
		this.topRow = new JPanel();
		this.bottomRow = new JPanel();
		this.canMakeAccusation = true;
		
		
		setLayout(new GridLayout(0,1));
		
		board = Board.getInstance();
		
		playerName.setEditable(false);
		guessText.setEditable(false);
		guessResultText.setEditable(false);
		rollNumber.setEditable(false);
		
		// Add the three panels to the top row
		topRow.setLayout(new GridLayout(1,3));
		topRow.add(makePlayerPanel());
		topRow.add(makeRollPanel());
		topRow.add(makeButtons());
		
		// Add the two guess panels side by side to the bottom row
		bottomRow.setLayout(new GridLayout(1,2));
		bottomRow.add(makeGuessPanel());
		bottomRow.add(makeGuessResultPanel());
		
		if (board.getCurrPlayer().isHuman()) {
			board.setDiplayTarget(true);
		}
		//Set initial conditions
		board.calcTargets(board.getCell(board.getCurrPlayer().getRow(), board.getCurrPlayer().getCol()), board.getDieRoll());
		this.setTurn(board.getCurrPlayer(), board.getDieRoll());
		
		// Construct the overall panel
		add(topRow);
		add(bottomRow);
			
	}
	
	public static GameControlPanel getInstance() {
		return theInstance;
	}
	
	public JPanel makeButtons() {
		JPanel buttonPanel = new JPanel();
		JButton moveButton = new JButton("NEXT!");
		JButton makeAccusation = new JButton("Make Accusation");
		buttonPanel.setLayout(new GridLayout(1,2));
		buttonPanel.add(makeAccusation);
		buttonPanel.add(moveButton);
		buttonPanel.setVisible(true);
		
		makeAccusation.addActionListener(new ActionListener() {
			Board board = Board.getInstance();
			
			public void actionPerformed(ActionEvent e) {
				if (canMakeAccusation && board.getCurrPlayer().isHuman()) {
					AccusationWindow accusation = new AccusationWindow();
					accusation.setVisible(true);
				} else {
					JOptionPane.showMessageDialog(null,"Can't Make Accusation","Can't Make an Accusation Now", JOptionPane.INFORMATION_MESSAGE);
				}
			}
		});
		
		moveButton.addActionListener(new ActionListener() {
			Board board = Board.getInstance();
			public void actionPerformed(ActionEvent e) {
				board.clearTargets();
				// if current human isn't finished
				if (!this.board.getHumanPlayer().getIsFinished()) {
						JOptionPane.showMessageDialog(null,"Finish your turn!","finish your turn", JOptionPane.INFORMATION_MESSAGE);
				} else {
						this.board.gotoNextPlayer();
						this.board.rollDie();
						
						// Calc targets based off of the current player's position and die roll
						if (board.getCurrPlayer().isHuman()) {
							board.setDiplayTarget(true);
							board.calcTargets(this.board.getCell(board.getCurrPlayer().getRow(), board.getCurrPlayer().getCol()),this.board.getDieRoll());
							board.repaint();
						} else {
							board.setDiplayTarget(false);
							board.repaint();
						}
						
						// update the game control panel
						setTurn(board.getCurrPlayer(), board.getDieRoll());
						
						// Is the new player human?
						if(board.getCurrPlayer().isHuman()) {
							//display targets
							
							
							//flag unfinished
							this.board.getCurrPlayer().setIsFinished(false);
						} else {
							//do accusation? (DUMMY)
						
							//do move
							board.setDiplayTarget(false);
							board.calcTargets(this.board.getCell(board.getCurrPlayer().getRow(), board.getCurrPlayer().getCol()),this.board.getDieRoll());
							
							board.getCell(board.getCurrPlayer().getRow(), board.getCurrPlayer().getCol()).setOccupied(false);
						
							ComputerPlayer compPlayer = (ComputerPlayer) board.getCurrPlayer();
							BoardCell target = compPlayer.selectTarget(board.getTargets());
							compPlayer.setRow(target.getRow());
							compPlayer.setCol(target.getCol());
							
							target.setOccupied(true);
						
							//make a suggestion? (DUMMY)
							if (board.getCell(compPlayer.getRow(), compPlayer.getCol()).getIsRoom()) {
								board.handleSuggestion(compPlayer.createSuggestion(), compPlayer);
							}
						}
							
					}
				}
		});

		return buttonPanel;
	}
	
	// panel that displays current player's information, including name and color
	public JPanel makePlayerPanel() {
		JPanel playerPanel = new JPanel();
		JLabel playerIndicationLabel = new JLabel("Whose turn?");
		playerPanel.setLayout(new GridLayout(2,1));
		playerPanel.add(playerIndicationLabel);
		playerPanel.add(playerName);
		return playerPanel;
	}
	
	// panel that the player types their accusation guess into
	public JPanel makeGuessPanel() {
		JPanel guessPanel = new JPanel();
		guessPanel.add(guessText);
		guessPanel.setBorder(BorderFactory.createTitledBorder("Guess"));
		guessPanel.setLayout(new GridLayout(2,1));
		return guessPanel;
	}
	
	// panel that tells the player the result of their accusation
	public JPanel makeGuessResultPanel() {
		JPanel guessResultPanel = new JPanel();
		guessResultPanel.add(guessResultText);
		guessResultPanel.setBorder(BorderFactory.createTitledBorder("Guess Result"));
		guessResultPanel.setLayout(new GridLayout(2,1));
		return guessResultPanel;
	}
	
	// panel that gives information about the current roll
	public JPanel makeRollPanel() {
		JPanel rollPanel = new JPanel();
		JLabel rollLabel = new JLabel("Roll:");
		rollPanel.setLayout(new GridLayout(1,2));
		rollPanel.add(rollLabel);
		rollPanel.add(rollNumber);
		return rollPanel;
		
	}
	
	// changes the current player and their color to correctly indicate which
	// player's turn it is, including computer players
	public void setTurn(Player player, int roll) {
		playerName.setText(player.getName());
		playerName.setBackground(player.getColor());
		rollNumber.setText(Integer.toString(roll));
	}
	
	public void setGuess(String guess) {
		guessText.setText(guess);
	}
	
	public void setGuessResult(String result, Player playerDisproving) {
		if (playerDisproving == null) {
			guessResultText.setBackground(null);
		} else {
			guessResultText.setBackground(playerDisproving.getColor());
		}
		guessResultText.setText(result);
	}
	
	public void setAccusationStatus(boolean b) {
		canMakeAccusation = b;
	}
	
	
	/**
	 * Main to test the panel
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		GameControlPanel panel = new GameControlPanel();  // create the panel
		JFrame frame = new JFrame();  // create the frame 
		frame.setContentPane(panel); // put the panel in the frame
		frame.setSize(WIDTH, HEIGHT);  // size the frame
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
		frame.setVisible(true); // make it visible
		
		// test filling in the data
		// ComputerPlayer(String name, int r, int g, int b, boolean isHuman, int row, int col)
		panel.setTurn(new ComputerPlayer("Col. Mustard", 255, 165, 0, false, 0, 0), 5);
		panel.setGuess( "I have no guess!");
//		panel.setGuessResult( "So you have nothing?");
	}

	
}