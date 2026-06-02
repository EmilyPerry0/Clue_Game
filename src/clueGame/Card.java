package clueGame;

import java.util.Objects;

//CLASS (Card): Small class that contains the vital information for game cards
//AUTHORS: Emily Perry and Ethan Leuthauser
//DATE: 3/29/2024
//COLLABORATORS: NONE
//SOURCES: NONE

public class Card {

	private String cardName;
	private CardType cardEnum;

	public Card(String nameInput, CardType cardInputType) {
		this.cardEnum = cardInputType;
		this.cardName = nameInput;
	}
	
	public CardType getCardType() {
		return this.cardEnum;
	}
	
	public String getCardName() {
		return this.cardName;
	}
	
	@Override
	public boolean equals(Object o) {
		if(!(o instanceof Card)) {
			return false;
		} else {
			return (this.cardName.equals(((Card)o).cardName) && this.cardEnum.equals(((Card)o).cardEnum));
		}
	}
	
	@Override
	public int hashCode() {
	    return Objects.hash(this.cardName, this.cardEnum);
	}

}
