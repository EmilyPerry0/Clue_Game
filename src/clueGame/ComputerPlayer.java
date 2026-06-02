package clueGame;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

//CLASS (ComputerPlayer): Child class of the player class. it determines different behavior for the AI to use.
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 4/2/24
//COLLABORATORS: NONE
//SOURCES: NONE

public class ComputerPlayer extends Player {

	public ComputerPlayer(String name, int r, int g, int b, boolean isHuman, int row, int col) {
		super(name, r, g, b, isHuman, row, col);
	}

	// Creates a suggestion that other players must try to disprove
	// the room is chosen by being the one that the player's in
	// the weapon and person are chosen randomly from all unseen cards
	public Solution createSuggestion() {
		Random randGen = new Random();
		Board currentBoard = Board.getInstance();
		
		Set<Card> unseenWeapons =  new HashSet<>();
		Set<Card> unseenPeople = new HashSet<>();
		Set<Card> unseenCards = new HashSet<>();
		
		// make a list of all the cards this player has not seen
		for(Card currCard : currentBoard.getCards()) {
			if(!this.seenCards.contains(currCard)) {
				unseenCards.add(currCard);
			}
		}
		
		// Find the current room and make a card of it
		BoardCell currCell = currentBoard.getCell(super.getRow(), super.getCol());
		Room currRoom = currentBoard.getRoom(currCell.getInitial());
		String currRoomName = currRoom.getName();
		Card currentRoomCard = new Card(currRoomName, CardType.ROOM);
		
		// separate the seen cards into people and weapons
			// we don't care about the room cards because a player can only
			// guess the room they're in
		for (Card card : unseenCards) {
			if (card.getCardType() == CardType.WEAPON) {
				unseenWeapons.add(card);
			} else if (card.getCardType() == CardType.PERSON) {
				unseenPeople.add(card);
			}
		}
		
		// Choose random weapons and person cards from those the player
		// hasn't seen
		int weaponIndex = randGen.nextInt(unseenWeapons.size());
		int personIndex = randGen.nextInt(unseenPeople.size());
		int currentIndex = 0;
		Card solutionWeapon = null;
		Card solutionPerson = null;
		
		// weapon choice
		for (Card card : unseenWeapons) {
			if (currentIndex < weaponIndex) {
				currentIndex++;
			} else {
				currentIndex = 0;
				solutionWeapon = card;
				break;
			}
		}
		
		// person choice
		for (Card card : unseenPeople) {
			if (currentIndex < personIndex) {
				currentIndex++;
			} else {
				currentIndex = 0;
				solutionPerson = card;
				break;
			}
		}

		return new Solution(currentRoomCard, solutionPerson, solutionWeapon);
	}
	
	// Logic to determine where the computer should move to.
	// If they can go in a room they haven't seen the card of yet,
	// they will always do that. otherwise, move randomly.
	public BoardCell selectTarget(Set<BoardCell> availableTargets) {
		BoardCell currCell;
		String currRoomName;
		Room currRoom;
		Card currentRoomCard;
		Random randGen = new Random();
		Board currentBoard = Board.getInstance();
		int targetIndex = randGen.nextInt(availableTargets.size());
		int currentIndex = 0;
		
		// Check to see if there are any unseen rooms in the targets list.
		// If so, go there.
		for (BoardCell target : availableTargets) {
			currRoom = currentBoard.getRoom(target.getInitial());
			currRoomName = currRoom.getName();
			currentRoomCard = new Card(currRoomName, CardType.ROOM);
			if (target.getIsRoom()&& !(seenCards.contains(currentRoomCard))) {
				return target;
			}
		}
		
		// Since there are no unseen room options, choose movement randomly
		for (BoardCell target : availableTargets) {
			if (currentIndex < targetIndex) {
				currentIndex++;
			} else {
				return target;
			}
		}
		return null;
	}
}