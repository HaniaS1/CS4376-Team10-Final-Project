package cs4376;

public class DVD extends Item {
	// attributes
	private final int runtime;

	// constructor
	public DVD(int itemID, String itemDescription, String author, String genre, int runtime) {
		super(itemID, itemDescription, author, genre);
		this.runtime = runtime;
	}

	public int getRuntime() {
		return runtime;
	}

	@Override
	public int getLoanPeriodDays() {
		return 7;
	}
}