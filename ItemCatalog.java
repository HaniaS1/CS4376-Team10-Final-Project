package cs4376;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Knows every Item and keeps the status lists consistent with item status
 * (NFR1). Creator of Items, through ItemFactory.
 */
public class ItemCatalog {
	// attributes
	private final LinkedList<Item> completeItemsList = new LinkedList<Item>();
	private final LinkedList<Item> availableItemsList = new LinkedList<Item>();
	private final LinkedList<Item> borrowedItemsList = new LinkedList<Item>();
	private final LinkedList<Item> reservedItemsList = new LinkedList<Item>();
	private final ItemFactory itemFactory = new ItemFactory();

	/// Bill Pugh Singleton: only one instance of ItemCatalog
	private ItemCatalog() {
	}

	private static class Holder {
		private static final ItemCatalog INSTANCE = new ItemCatalog();
	}

	public static ItemCatalog getInstance() {
		return Holder.INSTANCE;
	}
	///

	// methods
	/** Creates a new item via the factory and stores it as AVAILABLE. */
	public Item addItem(String itemType, int itemID, String description, String author, String genre,
			String... details) {
		Item item = itemFactory.createItem(itemType, itemID, description, author, genre, details);
		completeItemsList.add(item);
		refile(item);
		return item;
	}

	public Item findItemByID(int itemID) {
		for (Item item : completeItemsList) {
			if (item.getItemID() == itemID) {
				return item;
			}
		}
		return null;
	}

	/** Moves the item to the one list that matches its current status. */
	public void refile(Item item) {
		availableItemsList.remove(item);
		borrowedItemsList.remove(item);
		reservedItemsList.remove(item);
		switch (item.getAvailabilityStatus()) {
		case AVAILABLE:
			availableItemsList.add(item);
			break;
		case BORROWED:
			borrowedItemsList.add(item);
			break;
		case RESERVED:
			reservedItemsList.add(item);
			break;
		}
	}

	// access attributes (read-only views)
	public List<Item> getCompleteItemsList() {
		return Collections.unmodifiableList(completeItemsList);
	}

	public List<Item> getAvailableItemsList() {
		return Collections.unmodifiableList(availableItemsList);
	}

	public List<Item> getBorrowedItemsList() {
		return Collections.unmodifiableList(borrowedItemsList);
	}

	public List<Item> getReservedItemsList() {
		return Collections.unmodifiableList(reservedItemsList);
	}
}