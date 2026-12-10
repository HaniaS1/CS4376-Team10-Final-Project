package cs4376;

public class ItemFactory {
	/**
	 * Creates an Item of the requested type. Type-specific values arrive in
	 * 'details': BOOK {isbn}, DVD {runtime}, CD {runtime, numberTracks},
	 * BOARDGAME {numberOfPlayers}. A switch is acceptable here: it is the one
	 * place where the concrete type must be chosen.
	 */
	public Item createItem(String itemType, int itemID, String description, String author, String genre,
			String... details) {
		switch (itemType.toUpperCase()) {
		case "BOOK":
			require(details, 1, itemType);
			return new Book(itemID, description, author, genre, details[0]);
		case "DVD":
			require(details, 1, itemType);
			return new DVD(itemID, description, author, genre, Integer.parseInt(details[0]));
		case "CD":
			require(details, 2, itemType);
			return new CD(itemID, description, author, genre, Integer.parseInt(details[0]),
					Integer.parseInt(details[1]));
		case "BOARDGAME":
			require(details, 1, itemType);
			return new BoardGame(itemID, description, author, genre, Integer.parseInt(details[0]));
		default:
			throw new IllegalArgumentException("Unknown item type: " + itemType);
		}
	}

	private void require(String[] details, int count, String itemType) {
		if (details == null || details.length < count) {
			throw new IllegalArgumentException(itemType + " needs " + count + " type-specific detail(s)");
		}
	}
}