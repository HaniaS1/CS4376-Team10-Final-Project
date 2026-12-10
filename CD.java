package cs4376;

public class CD extends Item {
	// attributes
	private final int runtime;
	private final int numberTracks;

	// constructor
	public CD(int itemID, String itemDescription, String author, String genre, int runtime, int numberTracks) {
		super(itemID, itemDescription, author, genre);
		this.runtime = runtime;
		this.numberTracks = numberTracks;
	}

	public int getRuntime() {
		return runtime;
	}

	public int getNumberTracks() {
		return numberTracks;
	}

	@Override
	public int getLoanPeriodDays() {
		return 7;
	}
}