package clueGame;

import java.awt.Color;
import java.awt.Graphics;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Random;
import java.util.Set;

//CLASS (Player): abstract class. it determines the common behavior for the computer and human players, and allows for grouping of them
//				  by common type of player
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 3/29/2024
//COLLABORATORS: NONE
//SOURCES: NONE


public abstract class Player implements Comparable<Player>{
	
	private String name;
	private Color color;
	private boolean isHuman;
	private int row;
	private Set<Card> hand;
	protected Set<Card> seenCards;
	private int col;
	private boolean isFinished;
	private boolean disproved;
	private boolean movedByPlayer;
	
	// Creates a Player With an RGB Value, Name,
	// Human Conditional & Starting Location (Row/Column)
	public Player(String name, int r, int g, int b, boolean isHuman, int row, int col) {
		this.name = name;
		this.color = new Color(r,g,b);
		// TRUE = HUMAN, FALSE = COMPUTER
		this.isHuman = isHuman;
		this.row = row;
		this.col = col;
		this.disproved = true;
		this.hand = new HashSet<Card>();
		this.seenCards = new HashSet<Card>();
		seenCards.clear();
		hand.clear();
		this.isFinished = false;
		this.movedByPlayer = false;
	}
	
	public void updateHand(Card card) {
		hand.add(card);
		this.updateSeen(card);
	}
	
	public void updateSeen(Card newCard) {
		this.seenCards.add(newCard);
	}
	
	public Card disproveSuggestion(Solution other) {
		int count = 0;
		HashSet<Card> matching = new HashSet<Card>();
		
		if (this.hand.contains(other.getPerson())) {
			count++;
			matching.add(other.getPerson());
		}
		if (this.hand.contains(other.getRoom())) {
			count++;
			matching.add(other.getRoom());
		}
		if (this.hand.contains(other.getWeapon())) {
			count++;
			matching.add(other.getWeapon());
		}
		
		Iterator<Card> cardIndex = matching.iterator();
		
		if (count == 0) {
			return null;
		} else if (count == 1) {
			return cardIndex.next();
		} else {
			Random randGen = new Random();
			int randomCard = randGen.nextInt(matching.size());
			for (int i = 0; i < randomCard; i++) {
				cardIndex.next();
			}
			return cardIndex.next();
		}
	}
	
	@Override
	public int compareTo(Player other) {
		// If All Attributes of The Two Players Are
		// Identical, Then The Compare To Returns 0
		if (this.name == other.getName() && this.color == other.getColor() &&
				this.isHuman == other.isHuman && this.row == other.getRow() &&
				this.col == other.getCol()) {
			return 0;
		// Otherwise 1
		} else {
			return 1;
		}
	}
	
	public void draw(Graphics g, int width, int height) {
		g.setColor(Color.BLACK);
		g.drawOval((this.col * width), (this.row * height), width, height);
		g.setColor(color);
		g.fillOval((this.col * width), (this.row * height), width, height);
	}
	
	// Getters and Setters

	public void setIsFinished(boolean isFinished) {
		this.isFinished = isFinished;
	}
	
	public String getName() {
		return name;
	}


	public Color getColor() {
		return color;
	}


	public boolean isHuman() {
		return isHuman;
	}
	
	public Set<Card> getHand() {
		return hand;
	}
	
	public Set<Card> getSeenCards() {
		return seenCards;
	}


	public int getRow() {
		return row;
	}


	public int getCol() {
		return col;
	}
	
	public boolean getDisproved() { 
		return disproved;
	}
	
	public boolean getIsFinished() {
		return this.isFinished;
	}
	
	public boolean getMovedByPlayer() {
		return this.movedByPlayer;
	}
	
	public void setRow(int row) {
		this.row = row;
	}


	public void setCol(int col) {
		this.col = col;
	}
	
	public void setDisproved(boolean b) {
		disproved = b;
	}
	
	public void setMovedByPlayer(boolean b) {
		this.movedByPlayer = b;
	}

} 
