package clueGame;

import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.*;

//CLASS (CardsPanel): Gui For Card Display
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 4/5/2024
//COLLABORATORS: NONE
//SOURCES: NONE
public class CardsPanel extends JPanel {
	
	private Player humanPlayer;
	private Board board;
	private JPanel knownCards;
	
	private static CardsPanel theInstance = new CardsPanel();
	
	
	private CardsPanel() {
		this.board = Board.getInstance();
		humanPlayer = board.getHumanPlayer();
		setLayout(new GridLayout(1,0));
		
		this.knownCards = new JPanel();
		this.knownCards.setLayout(new GridLayout(3,0));
		this.knownCards.setBorder(BorderFactory.createTitledBorder("Known Cards"));
		
		this.updatePanel();
		this.add(knownCards);
		
	}
	
	public static CardsPanel getInstance() {
		return theInstance;
	}
	
	// makes the template for each section of the cards panel,
	// setting up the seen and in hand sections for different types
	// of cards
	public JPanel makeGenericPanel(String borderName, Board board) {
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(0,1));
		panel.setBorder(BorderFactory.createTitledBorder(borderName));
		
		panel.add(new JLabel("In Hand:"));
		
		ArrayList<Card> handCards = new ArrayList<>();
		ArrayList<Card> seenCards = new ArrayList<>();
		
		if (borderName.equals("People")) {
			handCards = board.getHandPeople(humanPlayer);
			seenCards = board.getSeenPeople(humanPlayer);
		} else if (borderName.equals("Rooms")) {
			handCards = board.getHandRooms(humanPlayer);
			seenCards = board.getSeenRooms(humanPlayer);
		} else if (borderName.equals("Weapons")) {
			handCards = board.getHandWeapons(humanPlayer);
			seenCards = board.getSeenWeapons(humanPlayer);
		}
		
		for (Card card : handCards) {
			JTextField currCard = new JTextField(card.getCardName());
			currCard.setEditable(false);
			panel.add(currCard);
		}
		
		panel.add(new JLabel("Seen:"));
		
		for (Card card : seenCards) {
			JTextField currCard = new JTextField(card.getCardName());
			currCard.setEditable(false);
			panel.add(currCard);
		}
		return panel;
	}
	
	// creates a single card with its information in any panel
	public JTextField makeCardPanel(Card card) {
		JTextField text = new JTextField();
		text.setLayout(new GridLayout(0,1));
		// panel.setBackground()
		text.add(new JLabel(card.getCardName()));
		text.setEditable(false);
		return text;
	}
	
	// creates all the cards in a single section of the panel
	public JPanel cardsPanel(ArrayList<Card> cards) {
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(0, 1));
		for (Card card : cards) {
			panel.add(makeCardPanel(card));
		}
		return panel;
	}
	
	public void updatePanel() {	
		//take the current known cards out
		if(this.knownCards != null) {
			this.remove(knownCards);
		}
		
		//make a new known cards
		this.knownCards = new JPanel();
		this.knownCards.setLayout(new GridLayout(3,0));
		this.knownCards.setBorder(BorderFactory.createTitledBorder("Known Cards"));
		
		//add each of the 3 panels to the known Cards panel
		knownCards.add(makeGenericPanel("People", board));
		knownCards.add(makeGenericPanel("Rooms", board));
		knownCards.add(makeGenericPanel("Weapons", board));
		
		//add the knownCards panel to the main Jpanel
		this.add(knownCards);
		
		this.revalidate();
		this.repaint();
	}
	
	public static void main(String[] args) {
		Board currentBoard = Board.getInstance();
		currentBoard.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		currentBoard.initialize();
		for (Card card : currentBoard.getCards()) {
			currentBoard.getHumanPlayer().updateSeen(card);
		}
		CardsPanel panel = new CardsPanel();  // create the panel
		JFrame frame = new JFrame();  // create the frame
		frame.setContentPane(panel); // put the panel in the frame
		frame.setSize(200, 1100);  // size the frame
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
		frame.setVisible(true); // make it visible
	}	
}
