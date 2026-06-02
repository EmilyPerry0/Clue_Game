package clueGame;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.HashSet;
import java.util.Set;

// CLASS (BoardCell): Creates a BoardCell w/
//	- Doorway Boolean Option
//	- Room Boolean Option
//	- Adjacency List Addition
//	- Getters & Setters
// AUTHORS: Emily Perry and Ethan Leuthauser
// DATE: 3/8/2024
// COLLABORATORS: TAs Jack Brennan, Ian Marchbank, Michael Maggiore, Katheen Kelly, Brandon Lechten
// SOURCES: NONE
public class BoardCell {
	private char initial;
	private DoorDirection doorDirection;
	private boolean roomLabel;
	private boolean roomCenter;
	private char secretPassage;
	private Set<BoardCell> adjList;
	private boolean isRoom;
	private boolean isOccupied;
	private int cellWidth;
	private int cellHeight;
	private int boardOffsetX;
	private int boardOffsetY;
	private int row;
	private int col;
	private int doorWidth;
	private boolean targetFlag;
	private boolean isInTargetRoom;
	
	public BoardCell(int cellWidth, int cellHeight, int row, int col) {
		// basic board cell information
		this.adjList = new HashSet<>();
		this.isRoom = false;
		this.roomLabel = false;
		this.roomCenter = false;
		this.isOccupied = false;
		this.secretPassage = '0';
		this.doorWidth = 5;
		targetFlag = false;
		
		// information to aid with drawing the cells on the board
		this.cellWidth = cellWidth;
		this.cellHeight = cellHeight;
		this.boardOffsetX = (col) * cellWidth;
		this.boardOffsetY = (row) * cellHeight;
		this.row = row;
		this.col = col;
	}

	public void addAdjacency(BoardCell cell) {
		this.adjList.add(cell);
	}
	
	// This method gets called every time the board needs to redraw itself.
	// each board cell is a yellow rectangle with a black boarder if its 
	// a walkway, a gray rectangle if its a room, or a black rectangle if
	// its an inaccessible space.
	public void draw(Graphics g, int width, int height, boolean displayTarget) {
		g.setColor(Color.BLACK);
		g.drawRect(boardOffsetX, boardOffsetY, cellWidth, cellHeight);
		if(this.isInTargetRoom) {
			g.setColor(new Color(90, 0, 0));
		}else if (isRoom == true) {
			g.setColor(Color.GRAY);
		} else if (initial == 'X') {
			g.setColor(Color.BLACK);
		} else if (initial == 'W') {
			g.setColor(Color.YELLOW);
		}
		
		if (this.isRoom == true || initial == 'X') {
			g.fillRect(boardOffsetX, boardOffsetY, cellWidth, cellHeight);
		} else {
			if (displayTarget == true && targetFlag == true) {
				g.setColor(Color.RED);
			} else {
				g.setColor(Color.YELLOW);	
			}
			g.fillRect((this.col * width), (this.row * height), width, height);
			g.setColor(Color.BLACK);
			g.drawRect((this.col * width), (this.row * height), width, height);
		}
	}
	
	public boolean containsClick(int mouseX, int mouseY) {
		Rectangle rect = new Rectangle(boardOffsetX, boardOffsetY, cellWidth, cellHeight);
		if (rect.contains(new Point(mouseX, mouseY))) {
			return true;
		}
		return false;
	}
	
	public void setTargetFlag(boolean target) {
		this.targetFlag = target;
	}
	
	// this method is called after all the cells are drawn to put 
	// doors on top of the cells to show players how they can enter rooms.
	public void drawDoors(Graphics g, int width, int height) {
		g.setColor(Color.BLUE);
		
		switch (doorDirection) {
			case UP:
				g.fillRect(boardOffsetX, boardOffsetY-doorWidth, width, doorWidth);
				break;
			case DOWN:
				g.fillRect(boardOffsetX, boardOffsetY+cellHeight, width, doorWidth);
				break;
			case LEFT:
				g.fillRect(boardOffsetX-doorWidth, boardOffsetY, doorWidth, height);
				break;
			case RIGHT:
				g.fillRect(boardOffsetX+cellWidth, boardOffsetY, doorWidth, height);
				break;
			default:
				break;
		}
	}
	
	//Getters
	public Set<BoardCell> getAdjList() {
		return this.adjList;
	}
	
	public int getRow() {
		return this.row;
	}
	
	public int getCol() {
		return this.col;
	}
	
	
	public DoorDirection getDoorDirection() {
		return this.doorDirection;
	}
	
	public void setDoorDirection(DoorDirection input) {
		this.doorDirection = input;
	}

	public char getInitial() {
		return this.initial;
	}
	
	public void setInitial(char setInitial) {
		this.initial = setInitial;
	}

	public boolean isLabel() {
		return this.roomLabel;
	}

	public boolean isRoomCenter() {
		return this.roomCenter;
	}

	public char getSecretPassage() {
		return this.secretPassage;
	}
	
	public boolean isDoorway() {
		return this.doorDirection != DoorDirection.NONE;
	}

	public boolean getIsRoom() {
		return this.isRoom;
	}
	
	public boolean getIsOccupied() {
		return this.isOccupied;
	}
	
	public void setOccupied(boolean occupation) {
		this.isOccupied = occupation;
	}
	
	public boolean getIsLabel() {
		return this.roomLabel;
	}
	
	//Setters
	public void setIsRoom(boolean roomStatus){
		this.isRoom = roomStatus;
	}
	
	public void setRoomCenter(boolean roomCenter) {
		this.roomCenter = roomCenter;
	}
	public void setLabel(boolean isLabel) {
		this.roomLabel = isLabel;
	}
	
	public void setSecretPassage(char secretPassageLetter) {
		this.secretPassage = secretPassageLetter;
	}

	public void setHeight(int height) {
		this.cellHeight = height;
		this.boardOffsetY = this.row * this.cellHeight;
	}
	
	public void setWidth(int width) {
		//FIX BORDERS
		this.cellWidth = width;
		this.boardOffsetX = this.col * this.cellWidth;
	}

	public boolean isInTargetRoom() {
		return isInTargetRoom;
	}

	public void setInTargetRoom(boolean isInTargetRoom) {
		this.isInTargetRoom = isInTargetRoom;
	}
}