package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.BoardCell;
import clueGame.Card;
import clueGame.CardType;
import clueGame.ComputerPlayer;
import experiment.TestBoardCell;


//CLASS (ComputerAITest): test class for computer player decision making,
//						  including random (but reason based) suggestion 
//						  creation, and reason based room targeting.
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 4/2/24
//COLLABORATORS: NONE
//SOURCES: NONE
public class ComputerAITest {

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
	// Test the various ways computers can make suggestions
	public void computerCreatesSuggestion() {
		// Room matches suggesting player location
		
		// Dummy player that makes the suggestions that starts in the Mudroom
		ComputerPlayer player0 = new ComputerPlayer("Emily", 123, 63, 0, false, 1,1);
		
		//Player that only has the Mudroom card so that we know Mudroom was in the suggestion
		ComputerPlayer player1 = new ComputerPlayer("Ethan", 123, 63, 0, false, 24,24);
		
		player1.updateHand(mudroomCard);
		
		board.addPlayer(player0);
		board.addPlayer(player1);
		
		// Test with the correct room and the incorrect room
		
		Card testCard = player0.createSuggestion().getRoom();
		assertTrue(mudroomCard.equals(testCard));
		testCard = player1.createSuggestion().getRoom();
		assertFalse(mudroomCard.equals(testCard));
		
		// If only one weapon isn't seen, that's the one in the suggestion
		
		// add all but one weapon to seen list
		player0.updateSeen(macheteCard);
		player0.updateSeen(revolverCard);
		player0.updateSeen(katarCard);
		player0.updateSeen(harmonicaGunCard);
		player0.updateSeen(hookSwordCard);
		
		Card testCard1 = player0.createSuggestion().getWeapon();
		assertTrue(manCatcherCard.equals(testCard1));
		
		// If only one person isn't seen, that's the one in the suggestion
		player0.updateSeen(goldenrodCard);
		player0.updateSeen(honeydewCard);
		player0.updateSeen(chartreuseCard);
		player0.updateSeen(oldLaceCard);
		player0.updateSeen(chiffonCard);
		
		testCard = player0.createSuggestion().getPerson();
		assertTrue(millieCard.equals(testCard));
		
		// If multiple weapons not seen, one is selected at random
		player1.updateSeen(macheteCard);
		player1.updateSeen(revolverCard);
		player1.updateSeen(katarCard);
		player1.updateSeen(harmonicaGunCard);
		
		int firstWeapon = 0;
		int secondWeapon = 0;
		
		for (int run = 0; run < 20; run++) {
			Card suggestionCard =  player1.createSuggestion().getWeapon();
			if (suggestionCard.equals(hookSwordCard)) {
				firstWeapon++;
			} else if (suggestionCard.equals(manCatcherCard)) {
				secondWeapon++;
			}
		}
		
		assertTrue(firstWeapon > 3);
		assertTrue(secondWeapon > 3);
		assertEquals(firstWeapon + secondWeapon, 20);
		
		// If multiple people not seen, one is selected at random
		
		player1.updateSeen(goldenrodCard);
		player1.updateSeen(honeydewCard);
		player1.updateSeen(chartreuseCard);
		player1.updateSeen(oldLaceCard);
		
		int firstPerson = 0;
		int secondPerson = 0;
		
		for (int run = 0; run < 20; run++) {
			Card suggestionCard =  player1.createSuggestion().getPerson();
			if (suggestionCard.equals(millieCard)) {
				firstPerson++;
			} else if (suggestionCard.equals(chiffonCard)) {
				secondPerson++;
			}
		}
		
		assertTrue(firstPerson > 3);
		assertTrue(secondPerson > 3);
		assertEquals(firstPerson + secondPerson, 20);
	}
	
	@Test
	// Test various ways computers can select targets,
	// based on if the player can go to a room that it hasn't
	// seen the card of yet. 
	public void selectTargets() {
		
		int firstTarget = 0;
		int secondTarget = 0;
		int thirdTarget = 0;
		int fourthTarget = 0;
		
		// space with only walkways surrounding
		int testRow = 9;
		int testCol = 2;
		
		// If no rooms in target list, select move target randomly
		ComputerPlayer playerNoRoom = new ComputerPlayer("Ethan", 123, 63, 0, false, testRow, testCol);
		
		// Creates References To Adjacent
		// Cells From a Roll of 1
		BoardCell firstTestCell1 = board.getCell(testRow+1, testCol);
		BoardCell firstTestCell2 = board.getCell(testRow-1, testCol);
		BoardCell firstTestCell3 = board.getCell(testRow, testCol+1);
		BoardCell firstTestCell4 = board.getCell(testRow, testCol-1);
		
		Set<BoardCell> simulatedTargets = new HashSet<BoardCell>();
		simulatedTargets.add(firstTestCell1);
		simulatedTargets.add(firstTestCell2);
		simulatedTargets.add(firstTestCell3);
		simulatedTargets.add(firstTestCell4);
		
		BoardCell targetSelection;
		
		// Checks That Each Target is Found 3
		// Times For 40 Random Rolls
		for (int run = 0; run < 40; run++) {
			targetSelection = playerNoRoom.selectTarget(simulatedTargets);
			if (targetSelection.equals(firstTestCell1)) {
				firstTarget++;
			} else if (targetSelection.equals(firstTestCell2)) {
				secondTarget++;
			} else if (targetSelection.equals(firstTestCell3)) {
				thirdTarget++;
			} else if (targetSelection.equals(firstTestCell4)) {
				fourthTarget++;
			}
		}
		
		assertTrue(firstTarget > 3);
		assertTrue(secondTarget > 3);
		assertTrue(thirdTarget > 3);
		assertTrue(fourthTarget > 3);
		
		int sum = firstTarget + secondTarget + thirdTarget + fourthTarget;
		assertEquals(sum, 40);
		
		// If a target is in a room that has not been seen, select it
		testRow = 16;
		testCol = 6;
		
		ComputerPlayer player2 = new ComputerPlayer("Ethan", 123, 63, 0, false, testRow, testCol);
		
		simulatedTargets.clear();
		firstTestCell1 = board.getCell(testRow+1, testCol);
		firstTestCell2 = board.getCell(testRow-1, testCol);
		firstTestCell3 = board.getCell(testRow, testCol+1);
		firstTestCell4 = board.getCell(16, 2);
		
		simulatedTargets.add(firstTestCell1);
		simulatedTargets.add(firstTestCell2);
		simulatedTargets.add(firstTestCell3);
		simulatedTargets.add(firstTestCell4);
		
		// random card that is not the one we want to go into
		player2.updateHand(mudroomCard);
		
		BoardCell inRoom = board.getCell(16,2);
		
		targetSelection = player2.selectTarget(simulatedTargets);
		
		assertTrue(targetSelection.equals(inRoom));
		
		// If room in target list that has been seen, select target randomly
		firstTarget = 0;
		secondTarget = 0;
		thirdTarget = 0;
		fourthTarget = 0;
		
		player2.updateHand(bathroomCard);
		
		// Checks That Each Target is Found 3
		// Times For 40 Random Rolls
		for (int run = 0; run < 40; run++) {
			targetSelection = player2.selectTarget(simulatedTargets);
			if (targetSelection.equals(firstTestCell1)) {
				firstTarget++;
			} else if (targetSelection.equals(firstTestCell2)) {
				secondTarget++;
			} else if (targetSelection.equals(firstTestCell3)) {
				thirdTarget++;
			} else if (targetSelection.equals(firstTestCell4)) {
				fourthTarget++;
			}
		}
		
		assertTrue(firstTarget > 3);
		assertTrue(secondTarget > 3);
		assertTrue(thirdTarget > 3);
		assertTrue(fourthTarget >3);
		
		sum = firstTarget + secondTarget + thirdTarget + fourthTarget;
		assertEquals(sum, 40);
		
	}
}
