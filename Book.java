package cs4376;

public class Book extends Item {
	// attributes
	private final String ISBN;

	// constructor
	public Book(int itemID, String itemDescription, String author, String genre, String ISBN) {
		super(itemID, itemDescription, author, genre);
		this.ISBN = ISBN;
	}

	public String getISBN() {
		return ISBN;
	}

	@Override
	public int getLoanPeriodDays() {
		return 21;
	}
}