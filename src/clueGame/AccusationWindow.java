package clueGame;

import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

public class AccusationWindow extends JDialog {
	private JTextField currRoom;
	private JComboBox<String> personOptions;
	private final int WIDTH = 300;
	private final int HEIGHT = 300;
	private JComboBox<String> weaponOptions;
	private JComboBox<String> roomOptions;
	private final JLabel personLabel = new JLabel("Person:");
	private final JLabel roomLabel = new JLabel("Current Room:");
	private final JLabel weaponLabel  = new JLabel("Weapon:");
	private JButton submitButton = new JButton("Submit");
	private JButton cancelButton = new JButton("Cancel");
	
	public AccusationWindow() {
		
		Board board = Board.getInstance();
		CardsPanel cardsPanel = CardsPanel.getInstance();
		this.setTitle("Make an Accusation");
		
		setModal(true);
		
		roomOptions = new JComboBox<String>();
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
			} else if (card.getCardType().equals(CardType.ROOM)) {
				roomOptions.addItem(card.getCardName());
			}
		}
		
		submitButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Solution accusation = new Solution(new Card(currRoom.getText(), CardType.ROOM), new Card((String) personOptions.getSelectedItem(), CardType.PERSON), new Card((String) weaponOptions.getSelectedItem(), CardType.WEAPON));
				if (board.checkAccusation(accusation)) {
					JOptionPane.showMessageDialog(null, "You Win!");
				} else {
					JOptionPane.showMessageDialog(null, "You Lose!");
				}
				System.exit(ABORT);
			}
		});
		
		cancelButton.addActionListener(closeAction);
		
		setLayout(new GridLayout(4,2));
		setSize(WIDTH, HEIGHT);
		
		add(roomLabel);
		add(roomOptions);
		add(personLabel);
		add(personOptions);
		add(weaponLabel);
		add(weaponOptions);
		add(submitButton);
		add(cancelButton);
	}
}
