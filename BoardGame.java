package cs4376;

public class BoardGame extends Item {
	// attributes
	private final int numberOfPlayers;

	// constructor
	public BoardGame(int itemID, String itemDescription, String author, String genre, int numberOfPlayers) {
		super(itemID, itemDescription, author, genre);
		this.numberOfPlayers = numberOfPlayers;
	}

	public int getNumberOfPlayers() {
		return numberOfPlayers;
	}

	@Override
	public int getLoanPeriodDays() {
		return 14;
	}
}