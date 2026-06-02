package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import clueGame.*;

//CLASS (GameSetupTests): runs tests for all the things related to cards, dealing cards, loading players and weapons and rooms, and the difference between human and computer players
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 3/29/2024
//COLLABORATORS: NONE
//SOURCES: NONE

public class GameSetupTests {

	// Constants that I will use to test whether the file was loaded correctly
	public static final int LEGEND_SIZE = 11;
	public static final int NUM_ROWS = 30;
	public static final int NUM_COLUMNS = 29;
	public static final int NUM_PLAYERS = 6;
	public static final int NUM_WEAPONS = 6;
	public static final int NUM_ROOMS = 9;
	public static final int NUM_CARDS = 21;
	public static final int NUM_CARDS_IN_SOLUTION = 3;
	public static final int NUM_HUMANS = 1;
	public static final int NUM_COMPUTERS = 5;
	public static final int HUMAN_PLAYER_R = 218;
	public static final int HUMAN_PLAYER_G = 165;
	public static final int HUMAN_PLAYER_B = 32;
	public static final int COMPUTER_PLAYER_R = 173;
	public static final int COMPUTER_PLAYER_G = 205;
	public static final int COMPUTER_PLAYER_B = 0;
	public static final int COMPUTER_ROW = 20;
	public static final int COMPUTER_COL = 0;

	private static Board board;
	
	@BeforeAll
	public static void setUp() {
		// Board is singleton, get the only instance
		board = Board.getInstance();
		// set the file names to use my config files
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");		
		// Initialize will load config files 
		board.initialize();
	}
	
	@Test
	// tests the correct number of players and weapons were loaded from the setup file.
	public void loadPlayersWeapons() {
		// ensure correct number of players
		ArrayList<Player> players = board.getPlayers();
		assertEquals(NUM_PLAYERS, players.size());
		
		//ensure correct number of weapons loaded
		Set<Card> cards = board.getCards();
		int weapons = 0;
		for(Card currCard : cards) { 
			if (currCard.getCardType() == CardType.WEAPON) {
				weapons++;
			}
		}
		assertEquals(NUM_WEAPONS, weapons);		
	}
	
	@Test
	// tests that there are the correct amount of total cards created, and that the amount of each card type is correct.
	public void completeCardDeckTest() {
		int weapons = 0;
		int people = 0;
		int room = 0;
		
		Set<Card> cards = board.getCards();
		
		//count each card's card type
		for(Card currCard : cards) { 
			if (currCard.getCardType() == CardType.WEAPON) {
				weapons++;
			} else if (currCard.getCardType() == CardType.PERSON) {
				people++;
			} else if (currCard.getCardType() == CardType.ROOM) {
				room++;
			}
		}
		
		assertEquals(NUM_PLAYERS, people);
		assertEquals(NUM_WEAPONS, weapons);
		assertEquals(NUM_CARDS, cards.size());
		assertEquals(NUM_ROOMS, room);
		
	}
	
	@Test
	// tests all attributes of the player class were loaded from the setup file correctly
	public void createPlayerClasses() {
		ArrayList<Player> players = board.getPlayers();
		int numHumanPlayers = 0;
		int numComputerPlayers = 0;
		
		boolean humanNameCorrect = false;
		boolean computerName1Correct = false;
		
		boolean humanPlayerColorCorrect = false;
		boolean computerColor1Correct = false;
		
		boolean humanExists = false;
		boolean computerExists = false;
		
		boolean computerStartLoc = false;
		
		// test there's the correct number of human and computer players
		for (Player currPlayer: players) {
			if (currPlayer.isHuman()) {
				numHumanPlayers++;
			} else {
				numComputerPlayers++;
			}
		}
		
		assertEquals(numComputerPlayers, NUM_COMPUTERS);
		assertEquals(numHumanPlayers, NUM_HUMANS);
		
		// check player specific data, including player color, and specific player characters have the right starting attributes
		// various player characters are tested to ensure depth
		for (Player currPlayer: players) {
			if (currPlayer.getName().equals("Goldenrod")) {
				humanNameCorrect = true;
				if (currPlayer.isHuman()) {		
					humanExists = true;
					if (currPlayer.getColor().equals(new Color(HUMAN_PLAYER_R, HUMAN_PLAYER_G, HUMAN_PLAYER_B)) ) {
						humanPlayerColorCorrect = true;
					}
				}
				
			} else if (currPlayer.getName().equals("Honeydew")) {
				computerName1Correct = true;
				if (!currPlayer.isHuman()) {
					computerExists = true;
				}
			} else if (currPlayer.getName().equals("Chartreuse")) {
				if (currPlayer.getColor().equals(new Color(COMPUTER_PLAYER_R, COMPUTER_PLAYER_G, COMPUTER_PLAYER_B)) ) {
					computerColor1Correct = true;
				}
			} else if (currPlayer.getName().equals("Old Lace") &&
					currPlayer.getRow() == COMPUTER_ROW &&
					currPlayer.getCol() == COMPUTER_COL) {
				computerStartLoc = true;
			}
			
		}
		
		assertTrue(humanNameCorrect);
		assertTrue(computerName1Correct);
		
		assertTrue(humanPlayerColorCorrect);
		assertTrue(computerColor1Correct);
		
		assertTrue(computerExists);
		assertTrue(humanExists);
		
		assertTrue(computerStartLoc);
		
	}
	
	@Test
	// tests everything realted to card dealing including: player hand size, solution set size, solution set card types, and that there are no duplicates of anything.
	public void dealCardDeck() {
		ArrayList<Player> players = board.getPlayers();
		
		
		//deal cards to players
		int cardsPerPlayer = (NUM_CARDS - NUM_CARDS_IN_SOLUTION) / NUM_PLAYERS;
		int numCardsDealt = 0;
		int currentHandSize = 0;
		
		//make sure players have TOTAL_CARDS/NUM_PLAYERS cards
		for(Player currPlayer: players) {
			currentHandSize = currPlayer.getHand().size();
			assertEquals(currentHandSize, cardsPerPlayer); // FAILS
			numCardsDealt += currPlayer.getHand().size();
		}
		
		assertEquals(numCardsDealt, NUM_CARDS - NUM_CARDS_IN_SOLUTION);
		
		//deal cards to answer
		Set<Card> cardsInSol = board.getSolution();
		assertEquals(NUM_CARDS_IN_SOLUTION, cardsInSol.size());
		
		//make sure there's a room, weapon, player
		boolean roomInSol = false;
		boolean personInSol = false;
		boolean weaponInSol = false;
		for(Card currCard: cardsInSol) {
			if(currCard.getCardType().equals(CardType.ROOM)) {
				roomInSol = true;
			}else if(currCard.getCardType().equals(CardType.PERSON)) {
				personInSol = true;
			}else if(currCard.getCardType().equals(CardType.WEAPON)) {
				weaponInSol = true;
			}
		}
		
		assertTrue(roomInSol);
		assertTrue(personInSol);
		assertTrue(weaponInSol);
		
		// ensure no card dealt twice
		Set<Card> foundCards = new HashSet<>();
		boolean duplicateCard = false;
		
		for(Player currPlayer: players) {
			Set<Card> currHand = currPlayer.getHand();
			for(Card currCard: currHand) {
				if(foundCards.contains(currCard)) {
					duplicateCard = true;
					break;
				}else {
					foundCards.add(currCard);
				}
			}
		}
		
		assertFalse(duplicateCard);
		
	}
	

}
