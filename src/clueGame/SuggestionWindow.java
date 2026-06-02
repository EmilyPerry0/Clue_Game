package clueGame;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextField;

public class SuggestionWindow extends JDialog {
	private JTextField currRoom;
	private JComboBox<String> personOptions;
	private final int WIDTH = 300;
	private final int HEIGHT = 300;
	private JComboBox<String> weaponOptions;
	private final JLabel personLabel = new JLabel("Person:");
	private final JLabel roomLabel = new JLabel("Current Room:");
	private final JLabel weaponLabel  = new JLabel("Weapon:");
	private JButton submitButton = new JButton("Submit");
	private JButton cancelButton = new JButton("Cancel");
	
	public SuggestionWindow() {
		
		Board board = Board.getInstance();
		CardsPanel cardsPanel = CardsPanel.getInstance();
		
		setModal(true);
		this.setTitle("Make a Suggestion");
		
		personOptions = new JComboBox<String>();
		weaponOptions = new JComboBox<String>();
		
		ActionListener closeAction = new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setVisible(false);
				dispose();
			}
		};

		currRoom = new JTextField(board.getRoom(board.getCell(board.getCurrPlayer().getRow(), board.getCurrPlayer().getCol()).getInitial()).getName());
		
		for (Player currPlayer : board.getPlayers()) {
			personOptions.addItem(currPlayer.getName());
		}
		for (Card card : board.getCards()) {
			if (card.getCardType().equals(CardType.WEAPON)) {
				weaponOptions.addItem(card.getCardName());
			}
		}
		
		submitButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Solution suggestion = new Solution(new Card(currRoom.getText(), CardType.ROOM), new Card((String) personOptions.getSelectedItem(), CardType.PERSON), new Card((String) weaponOptions.getSelectedItem(), CardType.WEAPON));
				board.handleSuggestion(suggestion, board.getCurrPlayer());
				board.repaint();
				
				setVisible(false);
				dispose();
			}
		});
		
		cancelButton.addActionListener(closeAction);
		
		setLayout(new GridLayout(4,2));
		setSize(WIDTH, HEIGHT);
		
		add(roomLabel);
		add(currRoom);
		add(personLabel);
		add(personOptions);
		add(weaponLabel);
		add(weaponOptions);
		add(submitButton);
		add(cancelButton);
	}
}
