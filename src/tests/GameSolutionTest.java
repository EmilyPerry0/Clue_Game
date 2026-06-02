package tests;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.*;

import clueGame.*;

public class GameSolutionTest {
	private static Board board;
	private static Card bathroomCard, nurseryCard, kitchenCard, diningRoomCard, officeCard, gymCard, 
						bedroomCard, mudroomCard, winecellarCard, goldenrodCard, honeydewCard, chartreuseCard,
						chiffonCard, oldLaceCard, millieCard, macheteCard, revolverCard, katarCard, harmonicaGunCard,
						hookSwordCard, manCatcherCard;
	
	@BeforeAll
	public static void setUp() {
		//board is singleton, get the only instance
		board = Board.getInstance();
		//set filenames
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		board.initialize();
		
		//create some card constants for the tests
		
		//rooms
		bathroomCard = new Card("Bathroom", CardType.ROOM);
		nurseryCard = new Card("Nursery", CardType.ROOM);
		kitchenCard = new Card("Kitchen", CardType.ROOM);
		diningRoomCard = new Card("Dining Room", CardType.ROOM);
		officeCard = new Card("Office", CardType.ROOM);
		gymCard = new Card("Gym", CardType.ROOM);
		bedroomCard = new Card("Bedroom", CardType.ROOM);
		mudroomCard = new Card("Mudroom", CardType.ROOM);
		winecellarCard = new Card("Winecellar", CardType.ROOM);
		
		//people
		goldenrodCard = new Card("Goldenrod", CardType.PERSON);
		honeydewCard = new Card("Honeydew", CardType.PERSON);
		chartreuseCard = new Card("Chartreuse", CardType.PERSON);
		oldLaceCard = new Card("Old Lace", CardType.PERSON);
		chiffonCard = new Card("Chiffon", CardType.PERSON);
		millieCard = new Card("Mille", CardType.PERSON);
		
		//weapons
		macheteCard = new Card("Machete", CardType.WEAPON);
		revolverCard = new Card("Revolver", CardType.WEAPON);
		katarCard = new Card("Katar", CardType.WEAPON);
		harmonicaGunCard = new Card("Harmonica Gun", CardType.WEAPON);
		hookSwordCard = new Card("Hook Sword", CardType.WEAPON);
		manCatcherCard = new Card("Man Catcher", CardType.WEAPON);
		
		board.setAnswer(winecellarCard, goldenrodCard, macheteCard);
	}
	
	@Test
	public void testAccusation() {
		assertTrue(board.checkAccusation(new Solution(winecellarCard, goldenrodCard, macheteCard)));
		
		//change one of the cards at a time
		assertFalse(board.checkAccusation(new Solution(winecellarCard, goldenrodCard, revolverCard)));
		assertFalse(board.checkAccusation(new Solution(gymCard, goldenrodCard, macheteCard)));
		assertFalse(board.checkAccusation(new Solution(winecellarCard, honeydewCard, macheteCard)));
		
	}
	
	@Test
	public void disproveSuggestion() {
		int cardOneMatch = 0;
		int cardTwoMatch = 0;
		
		// Test Player Initialized
		
		ComputerPlayer testPlayer = new ComputerPlayer("Mille", 123, 63, 0, false, 29, 19);
		testPlayer.updateHand(revolverCard);
		testPlayer.updateHand(gymCard);
		testPlayer.updateHand(honeydewCard);
		
		// No Cards Matching (Solution object)
		
		Solution noMatching = new Solution(nurseryCard, chartreuseCard, harmonicaGunCard);
		
		// No Cards Matching (test)
		
		assertEquals(testPlayer.disproveSuggestion(noMatching), null);
		
		// One Card Matching (Solution object)
		
		Solution oneMatching = new Solution(nurseryCard, chartreuseCard, revolverCard);
		
		// One Card Matching (test)
		
		assertEquals(testPlayer.disproveSuggestion(oneMatching), revolverCard);
		
		// >1 Card Matching (Solution object)
		
		Solution twoMatching = new Solution(gymCard, chartreuseCard, revolverCard);
		
		// >1 Card Matching (test)
		
		for (int run = 0; run < 20; run++) {
			Card suggestionCard = testPlayer.disproveSuggestion(twoMatching);
			if (suggestionCard.equals(revolverCard)) {
				cardOneMatch++;
			} else if (suggestionCard.equals(gymCard)) {
				cardTwoMatch++;
			}
		}
		
		assertTrue(cardOneMatch+cardTwoMatch == 20);
		assertTrue(cardOneMatch > 3);
		assertTrue(cardTwoMatch > 3);
		
	}
	
	@Test
	public void handleSuggestion() {
		
		Solution testSuggestion = new Solution(nurseryCard, chartreuseCard, revolverCard);
		
		// Dummy player that makes the suggestions
		ComputerPlayer player0 = new ComputerPlayer("Emily", 123, 63, 0, false, 29, 19);
		
		// No Players Can Disprove
		
		ComputerPlayer player1 = new ComputerPlayer("Mille", 123, 63, 0, false, 29, 19);
		player1.updateHand(gymCard);
		player1.updateHand(goldenrodCard);
		player1.updateHand(manCatcherCard);
		
		board.clearPlayers();
		
		
		board.addPlayer(player0);
		board.addPlayer(player1);
		
		assertEquals(board.handleSuggestion(testSuggestion, player0), null);
		
		// Only Suggesting Player Can Disprove
		
		player0.updateHand(nurseryCard);
		assertEquals(board.handleSuggestion(testSuggestion, player0), null);
		
		// Only Human Player Can Disprove
		
		board.clearPlayers();
		board.addPlayer(player0);
		
		ComputerPlayer playerHuman = new ComputerPlayer("Goldenrod", 218, 165, 32, true, 10, 4);
		playerHuman.updateHand(kitchenCard);
		playerHuman.updateHand(chartreuseCard);

		board.addPlayer(playerHuman);
		
		assertEquals(board.handleSuggestion(testSuggestion, player0), chartreuseCard);
		
		// Suggestion That Two Players Can Disprove
		
		ComputerPlayer player5 = new ComputerPlayer("Goldenrod", 218, 165, 32, false, 29, 19);
		player5.updateHand(winecellarCard);
		player5.updateHand(revolverCard);
		player5.updateHand(officeCard);
		
		board.addPlayer(player5);
		
		assertEquals(board.handleSuggestion(testSuggestion, player0), chartreuseCard);
		board.clearPlayers();
	}
	
}
