package clueGame;

// CLASS (Room): Getters & Setters For Rooms and Room Properties
// AUTHORS: Emily Perry and Ethan Leuthauser
// DATE: 3/4/2024
//COLLABORATORS: TAs Jack Brennan, Ian Marchbank, Michael Maggiore, Katheen Kelly, Brandon Lechten
// SOURCES: NONE
public class Room {

	private String name;
	private BoardCell centerCell;
	private BoardCell labelCell;
	private boolean hasSecretPassage;
	
	public Room(String roomName) {
		this.name = roomName;
		this.hasSecretPassage = false;
	}
	
	//Getters
	public String getName() {
		return this.name;
	}

	public BoardCell getLabelCell() {
		return this.labelCell;
	}

	public BoardCell getCenterCell() {
		return this.centerCell;
	}
	
	public boolean getHasSecretPassage() {
		return this.hasSecretPassage;
	}
	
	//Setters
	public void setLabelCell(BoardCell cell) {
		this.labelCell = cell;
	}
	
	public void setCenterCell(BoardCell cell) {
		this.centerCell = cell;
	}
	
	public void setHasSecretPassage(boolean hasSecretPassage) {
		this.hasSecretPassage = hasSecretPassage;
	}
}
