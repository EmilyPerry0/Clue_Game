package clueGame;

import java.util.HashSet;
import java.util.Set;

//CLASS (Solution): contains information about the game solution and stores it seperately from the rest of the deck. each
//					type of card can be accessed seperately for whatever purposes are needed. 
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 3/29/2024
//COLLABORATORS: NONE
//SOURCES: NONE


public class Solution {
	private Card room;
	private Card person;
	private Card weapon;
	private Set<Card> solution;
	
	// Sets Instance Variables,
	// Clears The Solution Set,
	// Adds The Cards to The Solution Set
	public Solution(Card roomSol, Card personSol, Card weaponSol) {
		this.room = roomSol;
		this.person = personSol;
		this.weapon = weaponSol;
		this.solution = new HashSet<>();
		solution.clear();
		solution.add(person);
		solution.add(weapon);
		solution.add(room);
	}

	public Card getRoom() {
		return room;
	}

	public Card getPerson() {
		return person;
	}

	public Card getWeapon() {
		return weapon;
	}
	
	public Set<Card> solutionSet() {
		return solution;
	}
	
	@Override 
	public boolean equals(Object o) {
		if(!(o instanceof Solution)) {
			return false;
		}else {
			return this.room.equals(((Solution)o).getRoom()) && this.person.equals(((Solution)o).getPerson())
					&& this.weapon.equals(((Solution)o).getWeapon());
		}
	}
	
	@Override
	public String toString() {
		return room.getCardName() + ", " + person.getCardName() + ", " + weapon.getCardName();
	}
}
