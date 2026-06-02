package clueGame;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import java.util.Random;

// CLASS (Board): Sets Up The Board For ClueGame
// AUTHORS: Emily Perry and Ethan Leuthauser
// DATE: 4/8/2024
// COLLABORATORS: TAs Jack Brennan, Ian Marchbank, Michael Maggiore, Katheen Kelly, Brandon Lechten
// SOURCES: NONE
public class Board extends JPanel {

	private ArrayList<Card> dealtCards = new ArrayList<>();
	private ArrayList<String[]> fullLayout;
	private BoardCell[][] grid;
	private boolean solutionHasPerson;
	private boolean solutionHasRoom;
	private boolean solutionHasWeapon;
	private Card cardToDeal;
	private Card solutionPerson;
	private Card solutionRoom;
	private Card solutionWeapon;
	private int numColumns;
	private int numPlayers;
	private boolean displayTargets;
	private int numRooms;
	private boolean setupConfigSuccess = false;
	private int numRows;
	private static final int DOOR_TEXT_LENGTH = 2;
	private int numWeapons;
	private int randomCard;
	private int currPlayerIndex;
	private int currRoll;
	private Map<Character, Room> roomMap;
	private Map<Character, Room> spaceMap;
	private Random randGen = new Random();
	private Solution solution;
	private String layoutConfigFile;
	private String setupConfigFile;
	private String currGuessResult;
	private Set<BoardCell> targets;
	private Set<BoardCell> visited;
	private ArrayList<Player> players;
	private Set<Card> cards;
	private Player humanPlayerObject;
	private Player currPlayer;
	private GameControlPanel controlPanel;
	private CardsPanel cardsPanel;
	// private SuggestionWindow suggestion;

	/*
	 * variable and methods used for singleton pattern
	 */
	private static Board theInstance = new Board();

	// constructor is private to ensure only one can be created
	private Board() {
		super() ;
		this.numRows = 0;
		this.numColumns = 0;
		this.numPlayers = 0;
		this.numWeapons = 0;
		this.numRooms = 0;
		this.currPlayerIndex = 0;
		ArrayList<Card> dealtCards = new ArrayList<>();
		Random randGen = new Random();
		this.roomMap = new HashMap<>();
		this.spaceMap = new HashMap<>();
		this.fullLayout = new ArrayList<>();
		this.players = new ArrayList<>();
		this.cards = new HashSet<>();
		this.solutionHasRoom = false;
		this.solutionHasPerson = false;
		this.solutionHasWeapon = false;
		this.solution = null;
		this.rollDie();
		this.displayTargets = false;
		this.currGuessResult = "";
		// Set up the mouse listener for clicking on the board
		addMouseListener(new MouseListener() {
			public void mouseClicked(MouseEvent event) {
				// make sure the player can't move twice
				if (!currPlayer.getIsFinished()) {
					double cellWidth = getWidth() / numColumns;
					double cellHeight = getHeight() / numRows;
					// get the cell that was clicked on
					if ((event.getY() / (int) cellHeight) < numRows && (event.getX() / (int) cellWidth) < numColumns) {
						BoardCell currCell = getCell(event.getY() / (int) cellHeight, event.getX() / (int) cellWidth);
						// if the cell that was clicked on is in a room, 
						// change it to the center cell for targeting purposes
						if(currCell.getIsRoom()) {
							currCell = getRoom( currCell.getInitial()).getCenterCell();
						}
						
						// if the cell that was clicked on was valid, move there
						if(targets.contains(currCell)) {
							getCell(currPlayer.getRow(), currPlayer.getCol()).setOccupied(false);
							currPlayer.setRow(currCell.getRow());
							currPlayer.setCol(currCell.getCol());
							
							currPlayer.setIsFinished(true);
							controlPanel = GameControlPanel.getInstance();
							
							controlPanel.setAccusationStatus(false);
							clearTargets();
							repaint();
							
							if(!currCell.getIsRoom()) {
								currCell.setOccupied(true);
							} else {
								SuggestionWindow suggestion = new SuggestionWindow();
								suggestion.setVisible(true);
							}
						}
						
						// if the clicked cell was not valid, display an error message
						if (!targets.contains(currCell)) {
							JOptionPane.showMessageDialog(null, "Invalid Option", "Invalid Option", JOptionPane.INFORMATION_MESSAGE);
						}
					}
				} else {
					JOptionPane.showMessageDialog(null, "Finish The Current Turn", "Unfinished Turn", JOptionPane.INFORMATION_MESSAGE);
				}
			}
			//unused mouse listeners
			public void mouseReleased(MouseEvent event) {}
			public void mouseEntered(MouseEvent event) {}
			public void mouseExited(MouseEvent event) {}
			public void mousePressed(MouseEvent event) {}
			
		});
	}
	// this method returns the only Board
	public static Board getInstance() {
		return theInstance;
	}

	/*
	 * initialize the board (since we are using singleton pattern)
	 */
	public void initialize() {
		try {
			loadSetupConfig();
			loadLayoutConfig();
			createBoard();
			setupBasicBoardProperties();
			deal();
			this.repaint();
		} catch (BadConfigFormatException e) {
			System.out.println(e);
		}
	}
	
	public void clearDataStructures() {
		this.cards.clear();
		this.players.clear();
		this.roomMap.clear();
		this.spaceMap.clear();
		this.dealtCards.clear();
		this.fullLayout.clear();
	}

	//loads the setup.txt file and sets up the room map
	//sets the number of rows and columns that should be in the board
	public void loadSetupConfig() throws BadConfigFormatException {
		//Clear the variables so they don't interfere with other tests or instances
		this.numRows = 0;
		this.numColumns = 0;

		Scanner in;
		String inputString;
		String[] configSetupList;
		
		roomMap.clear();

		try {
			in = new Scanner(new FileReader(this.setupConfigFile));
		} catch(FileNotFoundException e) {
			System.out.println("Setup file not found.");
			return;
		}
		// Loop through the whole setup file and add the rooms to the room map
		//clear the hash sets because they might interfere with other tests
		clearDataStructures();
		
		while (in.hasNextLine()) {
			inputString = in.nextLine();

			//Make sure the line is not a comment
			if (!(inputString.substring(0,2)).equals("//")) {

				//Split each line into a 3 part list
				configSetupList = inputString.split(", ");

				//Make sure the line is describing a room
				if (configSetupList[0].equals("Room")) {
					//If the list is not of length 3, there is a format error
					if (configSetupList.length != 3) {
						in.close();
						throw new BadConfigFormatException();
					}

					roomMap.put((configSetupList[2]).charAt(0), new Room(configSetupList[1]));
					cards.add(new Card(configSetupList[1], CardType.ROOM));
					numRooms++;
				} else if (configSetupList[0].equals("Player")) { 
					//check format for player
					//FORMATCHECK
					//If the list is not of length 8, there is a format error
					if (configSetupList.length != 8) {
						in.close();
						throw new BadConfigFormatException();
					}

					switch (configSetupList[5]) {
						case "human":
							players.add(new HumanPlayer(configSetupList[1], Integer.valueOf(configSetupList[2]),Integer.valueOf(configSetupList[3]),Integer.valueOf(configSetupList[4]),true,Integer.valueOf(configSetupList[6]),Integer.valueOf(configSetupList[7])));
							setupConfigSuccess = true;
							break;
						case "computer":
							players.add(new ComputerPlayer(configSetupList[1], Integer.valueOf(configSetupList[2]),Integer.valueOf(configSetupList[3]),Integer.valueOf(configSetupList[4]),false,Integer.valueOf(configSetupList[6]),Integer.valueOf(configSetupList[7])));
							setupConfigSuccess = true;
							break;
						default:
							setupConfigSuccess = false;
							in.close();
							throw new BadConfigFormatException();
						}
					
				
					if (setupConfigSuccess == true) {
						cards.add(new Card(configSetupList[1], CardType.PERSON));
						numPlayers++;
					}
				} else if (configSetupList[0].equals("Space")) {
					//If the list is not of length 3, there is a format error
					if (configSetupList.length != 3) {
						in.close();
						throw new BadConfigFormatException();
					}
					Room spaceRoom = new Room(configSetupList[1]);
					spaceMap.put((configSetupList[2]).charAt(0), spaceRoom);
				} else if (configSetupList[0].equals("Weapon")) { 
					//check format for player
					//If the list is not of length 2, there is a format error
					if (configSetupList.length != 2) {
						in.close();
						throw new BadConfigFormatException();
					}
					cards.add(new Card(configSetupList[1], CardType.WEAPON));
					numWeapons++;
				}
			}
		}
		in.close();
		
		// Test For Winning Computer Player
		// players.get(2).setDisproved(false);
		
		//set the first player as the current player
		this.currPlayer = this.players.get(0);
		
		// find the human player
		for (Player player : players) {
			if (player.isHuman() == true) {
				humanPlayerObject = player;
			}
		}
	}

	//Process the config.csv file and set the number of rows and columns
	public void loadLayoutConfig() throws BadConfigFormatException {
		String inputString;
		Scanner in;
		String[] configLayoutList;
		boolean colsNotSet = true;

		// Clear the Layout ArrayList so that it does not interfere with other tests or instances
		fullLayout.clear();

		//Make sure the file exists as specified
		try {
			in = new Scanner(new FileReader(layoutConfigFile));

		} catch(FileNotFoundException e) {
			System.out.println("Layout file not found.");
			return;
		}

		//Loop through each row in the board grid
		while (in.hasNextLine()) {
			//We can find the final number of rows in the board by keeping a tally of how many rows are in the config file
			this.numRows++;

			//get every cell in the row
			inputString = in.nextLine();
			configLayoutList = inputString.split(",");
			fullLayout.add(configLayoutList);

			//the number of entries in the configLayoutList will be the number of columns
			if (colsNotSet) {
				this.numColumns = configLayoutList.length;
				colsNotSet = false;
			}

			//If the length of this row's configLayoutList is not the same as the previously recorded number of columns, there's a format exception
			if (configLayoutList.length != this.numColumns) {
				in.close();
				throw new BadConfigFormatException();
			}

			//Loop through each cell in this row
			for (String cell:configLayoutList) {

				//If this room is not in our roomMap, there's a format exception
				if (!(roomMap.containsKey(cell.charAt(0))) && !(spaceMap.containsKey(cell.charAt(0)))) {
					in.close();
					throw new BadConfigFormatException();
				}

				//if each cell's description is not 1 or 2 chars, there's a format exception
				if (cell.length() != 1 && cell.length() != 2) {
					in.close();
					throw new BadConfigFormatException();
				}
			}
		}
		in.close();
	}

	public void createBoard() {
		grid = new BoardCell[numRows][numColumns];

		//Just creates the cells for the board
		for(int row = 0; row < numRows; row++) {
			for(int col = 0; col < numColumns; col++) {
				//Creates a new boardCell
				int width = this.getWidth() / this.numColumns;
				int height = this.getHeight() / this.numRows;
				grid[row][col] = new BoardCell(width, height, row, col);
			

				//Sets room status
				char currentInit = (fullLayout.get(row))[col].charAt(0);
				if (roomMap.containsKey(currentInit)) {
					grid[row][col].setIsRoom(true);
				}
			}
		}
		this.repaint();
		for (Player player : players) {
			getCell(player.getRow(), player.getCol()).setOccupied(true);
		}
	}

	public void calcTargets(BoardCell cell, int pathLength) {
		// Instantiates Empty Visited & Target Sets
		this.visited = new HashSet<>();
		this.targets = new HashSet<>();

		// Adds a Starting Location & Runs Find All Targets
		this.visited.add(cell);
		this.findAllTargets(cell, pathLength);
		
		if(this.currPlayer.getMovedByPlayer()) {
			this.currPlayer.setMovedByPlayer(false);
			
			this.targets.add(cell);
			cell.setTargetFlag(true);
		}
	}

	public void findAllTargets(BoardCell thisCell, int numSteps) {
		
		// Initial Case, Creates Adjacency List
		Set<BoardCell> adjList = thisCell.getAdjList();

		// For Each Cell in The Adjacency List
		for(BoardCell adjListCell : adjList){
			adjListCell.setTargetFlag(false);
			// Make Sure It Has Not Been Visited
			// (can be ignored if so) 
			//and make sure the adjacent cell isn't occupied (unless it's a room)
			if (!(!adjListCell.getIsRoom() &&  adjListCell.getIsOccupied()) && !this.visited.contains(adjListCell)) {
				this.visited.add(adjListCell);
				// If The Current Cell is a Room
				// It is Added to The Adjacency List
				if (adjListCell.getIsRoom()) {
					targets.add(adjListCell);
					// If There is Only One Remaining Move...
					// It is Added to The Adjacency )List
					// (Valid Move Target)
				} else if (numSteps == 1) {
					adjListCell.setTargetFlag(true);
					targets.add(adjListCell);
				} else {
					// Recursive Call on All Adjacent Cells
					// While There is Still Remaining Movement
					this.findAllTargets(adjListCell, numSteps - 1);
				}
				this.visited.remove(adjListCell);
			}
		}
		
		// if the player was moved during another player's suggestion, they can stay in that room
		
	}
	
	// make sure the old targeted cells are not still marked as targets visibly
	public void clearTargets() {
		for (BoardCell target : targets) {
			target.setTargetFlag(false);
		}
	}


	public void deal() {
		
		// Resets Truth Values For
		// Whether or Not The Solution Has
		// Been Created
		this.solutionHasRoom = false;
		this.solutionHasPerson = false;
		this.solutionHasWeapon = false;
		
		Iterator<Player> playerIndex = players.iterator();
		
		// Adds All of The Cards to an ArrayList
		// For Indexing
		for (Card card : cards) {
			dealtCards.add(card);
		}
		
		// For Every Card
		for (int index = 0; index < dealtCards.size(); index++) {
			
			// Selects a Random Card
			randomCard = randGen.nextInt(dealtCards.size());
			cardToDeal = dealtCards.get(randomCard);
			
			// If Each Solution Parameter Has
			// Not Been Parameterized, And
			// The Random Card Type Matches,
			// Set That Solution Type To The Card
			// And Set The Corresponding Conditional To
			// True
			if ((cardToDeal.getCardType()).equals(CardType.ROOM) && !solutionHasRoom) {
				solutionRoom = cardToDeal;
				solutionHasRoom = true;
			} else if ((cardToDeal.getCardType()).equals(CardType.PERSON) && !solutionHasPerson) {
				solutionPerson = cardToDeal;
				solutionHasPerson = true;
			} else if ((cardToDeal.getCardType()).equals(CardType.WEAPON) && !solutionHasWeapon) {
				solutionWeapon = cardToDeal;
				solutionHasWeapon = true;
			}
		}
		
		// Creates Solution
		this.setAnswer(solutionRoom, solutionPerson, solutionWeapon);
		
		// Removes Each Card From The
		// "Dealing" Hand if it is Present
		// In The Solution
		for (Card card : solution.solutionSet()) {
			dealtCards.remove(card);
		}
		
		// While Cards Have Still Not
		// Been Dealt
		while (!dealtCards.isEmpty()) {
			
			// Selects a Random Card
			randomCard = randGen.nextInt(dealtCards.size());
			cardToDeal = dealtCards.get(randomCard);
			
			// If We Have Iterated Through
			// All Players, Restart at The
			// First Player
			if (!playerIndex.hasNext()) {
				playerIndex = players.iterator();
			}
			
			// Remove The Dealt Card From The Available Deck
			dealtCards.remove(cardToDeal);
			
			// Update The Player Hand To Give Them Their New Card
			playerIndex.next().updateHand(cardToDeal);
		}
		
		// grab the cardsPanel since it should be ready now
		this.cardsPanel = CardsPanel.getInstance();
	}
	
	private void setupBasicBoardProperties() {
		//Does basic board property setup including fo
		for (int row = 0; row < numRows; row++) {
			for (int col = 0; col < numColumns; col++) {
				char currentInit = (fullLayout.get(row))[col].charAt(0);
				this.grid[row][col].setInitial(currentInit);

				this.setDoorDirections(row, col);
				this.setWalkwayAdjacencies(row, col);

				//Setting center and label cells of rooms
				//make sure the cell is of length 2
				if (fullLayout.get(row)[col].length() == 2) {
					if (fullLayout.get(row)[col].charAt(1) == '#'){
						//Setting label
						(grid[row][col]).setLabel(true);
						roomMap.get((fullLayout.get(row)[col].charAt(0))).setLabelCell(grid[row][col]);
					} else if (fullLayout.get(row)[col].charAt(1) == '*') {
						//setting center
						(grid[row][col]).setRoomCenter(true);
						roomMap.get((fullLayout.get(row)[col].charAt(0))).setCenterCell(grid[row][col]);
					}
				}
			}
		}
		for (int row = 0; row < numRows; row++) {
			for (int col = 0; col < numColumns; col++) {
				setDoorAdjacencies(row, col);
			}
		}
		
		// get the control panel now that the board is set up.
		this.controlPanel = GameControlPanel.getInstance();
	}
	
	public boolean checkAccusation(Solution guess) {
		return this.solution.equals(guess);
	}
	
	public Card handleSuggestion(Solution solution, Player suggestingPlayer) {
		Card result = null;
		
		// Move the suggested player to the suggested room
		for (Player player : players) {
			if (player.getName().equals(solution.getPerson().getCardName())) {
				//if the player was moved, let them stay there next turn
				if(player.getRow() != suggestingPlayer.getRow() && player.getCol() != suggestingPlayer.getCol()) {
					player.setMovedByPlayer(true);
				}
				
				player.setRow(suggestingPlayer.getRow());
				player.setCol(suggestingPlayer.getCol());

				repaint();
			}
		}
		
		Player playerDisproving = null;
		
		
		// Loop through all the players starting from the player after the one that made the suggestion.
		// If a player can disprove the suggestion, then return the card that
		// can disprove it. If no one can disprove, just return null
		int startingIndex = this.players.indexOf(suggestingPlayer);
		
		// Loop through all the players after the current player in the turn order
		for(int playerIndex = startingIndex+1; playerIndex < this.players.size(); playerIndex++) {
			if(this.players.get(playerIndex).disproveSuggestion(solution) != null && result == null) {
				result = this.players.get(playerIndex).disproveSuggestion(solution);
				playerDisproving = players.get(playerIndex);
			}
		}
		
		// Loop through all the players before the current player in the turn order
		for(int playerIndex = startingIndex-1; playerIndex >= 0; playerIndex--) {
			if(this.players.get(playerIndex).disproveSuggestion(solution) != null && result == null) {
				result = this.players.get(playerIndex).disproveSuggestion(solution);
				playerDisproving = players.get(playerIndex);
			}
		}
		//set the guess result
		if(result != null) {
			this.currGuessResult = result.getCardName();
		}
		
		//send the result to the gameControlPanel
		this.controlPanel.setGuess(solution.toString());
		
		// if no one disproved it, then say that and if a computer player's suggestion wasn't disproven, then 
		// they will win the next turn
		if(result == null) {
			this.controlPanel.setGuessResult("Suggestion Not Disproven!", null);
			if (!currPlayer.isHuman()) {
				currPlayer.setDisproved(false);
			}
		// else, someone disproved the suggestion
		} else {
			if (playerDisproving.isHuman() || this.currPlayer.isHuman()) {
				this.controlPanel.setGuessResult(currGuessResult, playerDisproving);
			} else {
				this.controlPanel.setGuessResult("Suggestion Disproven!", playerDisproving);
			}
			suggestingPlayer.updateSeen(result);
			this.cardsPanel.updatePanel();
		}
		
		this.controlPanel.repaint();
		
		//no other player can disprove the suggestion
		return result;
	}
	
	@Override
	// This method draws all of the game components for the board on the GUI.
	// this includes cells, rooms, walkways, walls, players, room names
	public void paintComponent(Graphics g) {
		// housekeeping / required super call
		super.paintComponent(g);
		
		// set the background color to black
		g.setColor(Color.BLACK);
		
		Set<BoardCell> targets = getTargets();
		ArrayList<BoardCell> targetRooms= new ArrayList<>();
		
		// get all the targets that are in rooms
		for (BoardCell target : targets) {
			if (target.getIsRoom()) {
				targetRooms.add(target);
			}
		}
		
		//ask each cell to draw itself on the board (and it's name if its 
		// a room) depending on what kind of cell it is.
		for(int row = 0; row < this.numRows; row++) {
			for(int col = 0; col < this.numColumns; col++) {
				grid[row][col].setInTargetRoom(false);
				for(BoardCell cell : targetRooms) {
					if(grid[row][col].getInitial() == (cell.getInitial()) && currPlayer.isHuman() && !currPlayer.getIsFinished()) {
						grid[row][col].setInTargetRoom(true);
					}
				}
				
				// the width and height of a cell can change when the window
				// gets resized, so update it every time it's drawn
				grid[row][col].setWidth(this.getWidth() / this.numColumns);
				grid[row][col].setHeight(this.getHeight() / this.numRows);
				grid[row][col].draw(g, ((this.getWidth() / this.numColumns)), (this.getHeight() / this.numRows), this.displayTargets);
				
				// names are drawn in blue in Arial font, size 20, bold.
				g.setColor(Color.BLUE);
				if (grid[row][col].isLabel() == true) {
					g.setFont(new Font("Arial", Font.BOLD, 20));
					g.drawString(roomMap.get(grid[row][col].getInitial()).getName(), ((this.getWidth() / this.numColumns) * col), ((this.getHeight() / this.numRows) * row));
				}
			}
		}
		
		
			
		// ask each cell to draw its door (with proper direction) on the board
		for(int row = 0; row < this.numRows; row++) {
			for(int col = 0; col < this.numColumns; col++) {
				grid[row][col].drawDoors(g, ((this.getWidth() / this.numColumns)), (this.getHeight() / this.numRows));
			}
		}
		
		// ask each player object to draw itself in its curent
		// position on the board
		for (Player currPlayer : players) {
			currPlayer.draw(g, ((this.getWidth() / this.numColumns)), (this.getHeight() / this.numRows));
		}
	}
	
	public void rollDie() {
		this.currRoll = randGen.nextInt(6) + 1;
	}
	
	// Getters
	
	public int getNumColumns() {
		return this.numColumns;
	}

	public Set<BoardCell> getAdjList(int row, int col) {
		return this.grid[row][col].getAdjList();
	}

	public BoardCell getCell(int row, int col) {
		return this.grid[row][col];
	}

	public ArrayList<Player> getPlayers(){
		return this.players;
	}

	public Set<Card> getCards(){
		return this.cards;
	}
	
	public Set<Card> getSolution() {
		return solution.solutionSet();
	}
	
	public Set<BoardCell> getTargets() {
		return this.targets;
	}
	
	public int getDieRoll() {
		return this.currRoll;
	}

	public Room getRoom(char c) {
		//searches the room map and the space map to return the correct value
		if (this.roomMap.containsKey(c)) {
			return this.roomMap.get(c);
		} else {
			return this.spaceMap.get(c);
		}
	}

	public Room getRoom(BoardCell cell) {
		char cellInitial = cell.getInitial();

		//checks to see if the cell is a room or a space, then returns the corresponding "room"
		if (this.roomMap.containsKey(cellInitial)) {
			return this.roomMap.get(cellInitial);
		} else {
			return this.spaceMap.get(cellInitial);
		}
	}
	
	public Player getHumanPlayer() {
		return this.humanPlayerObject;
	}

	public int getNumRows() {
		return this.numRows;
	}
	
	// Setters
	
	public void setConfigFiles(String csvLayout, String setupFile) {
		this.layoutConfigFile = "./data/" + csvLayout;
		this.setupConfigFile = "./data/" + setupFile;
	}
	
	public void clearPlayers() {
		players.clear();
	}
	
	public void addPlayer(Player player) {
		players.add(player);
	}
	
	public void gotoNextPlayer() {
		//set the guess and guess result to be nothing
		this.controlPanel.setGuess("");
		this.controlPanel.setGuessResult("", null);
		this.controlPanel.repaint();
		
		if (this.currPlayer.isHuman()) {
			controlPanel.setAccusationStatus(true);
		}
		
		if(this.currPlayerIndex == this.players.size()-1) {
			this.currPlayerIndex = 0;
		}else {
			this.currPlayerIndex++;
		}
		this.currPlayer = this.players.get(this.currPlayerIndex);		
		if ((!currPlayer.isHuman()) && !currPlayer.getDisproved()) {
			JOptionPane.showMessageDialog(null, currPlayer.getName() + " Wins!");
			System.exit(ABORT);
		}
	}
	
	public void setAnswer(Card room, Card person,  Card weapon) {
		this.solution = new Solution(room, person, weapon);
	}
	
	private void setDoorDirections(int row, int col) {
		//Door direction
		if (fullLayout.get(row)[col].length() == DOOR_TEXT_LENGTH) {
			if (fullLayout.get(row)[col].charAt(1) == '^') {
				(grid[row][col]).setDoorDirection(DoorDirection.UP);

			} else if (fullLayout.get(row)[col].charAt(1) == '>') {
				(grid[row][col]).setDoorDirection(DoorDirection.RIGHT);

			} else if (fullLayout.get(row)[col].charAt(1) == 'v') {
				(grid[row][col]).setDoorDirection(DoorDirection.DOWN);

			} else if (fullLayout.get(row)[col].charAt(1) == '<') {
				(grid[row][col]).setDoorDirection(DoorDirection.LEFT);

			} else {
				(grid[row][col]).setDoorDirection(DoorDirection.NONE);
			}
			//If the space has just one char, it's not a door
		} else if (fullLayout.get(row)[col].length() != DOOR_TEXT_LENGTH) {
			(grid[row][col]).setDoorDirection(DoorDirection.NONE);
		}
	}

	private void setWalkwayAdjacencies(int row, int col) {
		// Walkways connect to adjacent walkways
		if (fullLayout.get(row)[col].charAt(0) == 'W') {
			if ((row - 1 >= 0) && fullLayout.get(row-1)[col].charAt(0) == 'W') {
				this.grid[row][col].addAdjacency(grid[row - 1][col]);
			}
			if ((col - 1 >= 0) && fullLayout.get(row)[col - 1].charAt(0) == 'W') {
				this.grid[row][col].addAdjacency(grid[row][col - 1]);
			}
			if (col + 1 != numColumns && fullLayout.get(row)[col + 1].charAt(0) == 'W') {
				this.grid[row][col].addAdjacency(grid[row][col + 1]);
			}
			if (row + 1 != numRows && fullLayout.get(row + 1)[col].charAt(0) == 'W') {
				this.grid[row][col].addAdjacency(grid[row + 1][col]);
			}
		}
	}

	private void setDoorAdjacencies(int row, int col) {
		char adjInitial;
		if (fullLayout.get(row)[col].length() == DOOR_TEXT_LENGTH) {
			switch (fullLayout.get(row)[col].charAt(1)) {
			case '^':
				//Adjacency to center of room '^'
				adjInitial = grid[row-1][col].getInitial();
				this.grid[row][col].addAdjacency(roomMap.get(adjInitial).getCenterCell());
				//Adjacency from center of room to door '^'
				roomMap.get(adjInitial).getCenterCell().addAdjacency(this.grid[row][col]);
				break;
			case '>':
				//Adjacency to center of room '>'
				adjInitial = grid[row][col+1].getInitial();
				this.grid[row][col].addAdjacency(roomMap.get(adjInitial).getCenterCell());

				//Adjacency from center of room to door '>'
				roomMap.get(adjInitial).getCenterCell().addAdjacency(this.grid[row][col]);
				break;
			case 'v':
				//Adjacency to center of room 'v'
				adjInitial = grid[row+1][col].getInitial();
				this.grid[row][col].addAdjacency(roomMap.get(adjInitial).getCenterCell());

				//Adjacency from center of room to door 'v'
				roomMap.get(adjInitial).getCenterCell().addAdjacency(this.grid[row][col]);
				break;
			case '<':
				//Adjacency to center of room '<'
				adjInitial = grid[row][col-1].getInitial();
				this.grid[row][col].addAdjacency(roomMap.get(adjInitial).getCenterCell());

				//Adjacency from center of room to door '<'
				roomMap.get(adjInitial).getCenterCell().addAdjacency(this.grid[row][col]);
				break;
			default:
				//This means there's a character that's not a door indicator
				if (fullLayout.get(row)[col].charAt(1) != '#' && fullLayout.get(row)[col].charAt(1) != '*'){
					//setting the secret passage letter
					grid[row][col].setSecretPassage(fullLayout.get(row)[col].charAt(1));
					//Setting the adjacencies for the rooms
					roomMap.get(fullLayout.get(row)[col].charAt(0)).getCenterCell().addAdjacency(roomMap.get(fullLayout.get(row)[col].charAt(1)).getCenterCell());
				}
				break;
			}
		}
	}
	
	// Remove hand cards from seen list
	public ArrayList<Card> getSeenWeapons(Player player) {
		Set<Card> seenCards = player.getSeenCards();
		ArrayList<Card> weapons = new ArrayList<Card>();
		for (Card card : seenCards) {
			if (card.getCardType().equals(CardType.WEAPON) && !(player.getHand().contains(card))) {
				weapons.add(card);
			}
		}
		return weapons;
	}
	
	public ArrayList<Card> getSeenPeople(Player player) {
		Set<Card> seenCards = player.getSeenCards();
		ArrayList<Card> people = new ArrayList<Card>();
		for (Card card : seenCards) {
			if (card.getCardType().equals(CardType.PERSON) && !(player.getHand().contains(card))) {
				people.add(card);
			}
		}
		return people;
	}
	
	public ArrayList<Card> getSeenRooms(Player player) {
		Set<Card> seenCards = player.getSeenCards();
		ArrayList<Card> rooms = new ArrayList<Card>();
		for (Card card : seenCards) {
			if (card.getCardType().equals(CardType.ROOM)&& !(player.getHand().contains(card))) {
				rooms.add(card);
			}
		}
		return rooms;
	}
	
	public ArrayList<Card> getHandWeapons(Player player) {
		Set<Card> handCards = player.getHand();
		ArrayList<Card> weapons = new ArrayList<Card>();
		for (Card card : handCards) {
			if (card.getCardType().equals(CardType.WEAPON)) {
				weapons.add(card);
			}
		}
		return weapons;
	}
	
	public ArrayList<Card> getHandPeople(Player player) {
		Set<Card> handCards = player.getHand();
		ArrayList<Card> people = new ArrayList<Card>();
		for (Card card : handCards) {
			if (card.getCardType().equals(CardType.PERSON)) {
				people.add(card);
			}
		}
		return people;
	}
	
	public ArrayList<Card> getHandRooms(Player player) {
		Set<Card> handCards = player.getHand();
		ArrayList<Card> rooms = new ArrayList<Card>();
		for (Card card : handCards) {
			if (card.getCardType().equals(CardType.ROOM)) {
				rooms.add(card);
			}
		}
		return rooms;
	}
	
	
	public Player getCurrPlayer() {
		return this.currPlayer;
	}
	
	public void setDiplayTarget(boolean b) {
		this.displayTargets = b;
	}
	public String getCurrGuessResult() {
		return this.currGuessResult;
	}
	
}