package cs4376;

import java.time.LocalDate;

/** Demo driver for Borrow, Return, Reserve and claim expiry. */
public class Main {

	public static void main(String[] args) {
		ItemCatalog catalog = ItemCatalog.getInstance();
		MemberList members = new MemberList();
		LibraryFacade facade = new LibraryFacade(members, catalog, new NotificationSystem());

		// setup: items are created through the catalog (which uses ItemFactory)
		catalog.addItem("BOOK", 1, "Clean Code", "Robert C. Martin", "Programming", "978-0132350884");
		catalog.addItem("DVD", 2, "The Matrix", "Wachowskis", "Sci-Fi", "136");
		catalog.addItem("CD", 3, "Abbey Road", "The Beatles", "Rock", "47", "17");
		catalog.addItem("BOARDGAME", 4, "Catan", "Klaus Teuber", "Strategy", "4");
		members.addMember(new LibraryMember(1, "alice@example.com", "pw1"));
		members.addMember(new LibraryMember(2, "bob@example.com", "pw2"));
		members.addMember(new LibraryMember(3, "carol@example.com", "pw3"));

		LocalDate dec1 = LocalDate.of(2026, 12, 1);
		LocalDate dec4 = dec1.plusDays(3);
		LocalDate dec10 = dec1.plusDays(9);
		LocalDate dec16 = dec1.plusDays(15);

		header("1. BORROW (loan period differs by item type)", dec1);
		say(facade.startBorrowInteraction(1, 1, dec1)); // Alice, book: 21 days
		say(facade.startBorrowInteraction(1, 2, dec1)); // Alice, DVD: 7 days

		header("2. RESERVE a borrowed item", dec1);
		say(facade.startBorrowInteraction(2, 1, dec1)); // refused: borrowed
		say(facade.startReserveInteraction(2, 1, dec1)); // Bob queues
		say(facade.startReserveInteraction(3, 1, dec1)); // Carol queues
		say(facade.startReserveInteraction(2, 1, dec1)); // refused: duplicate
		say(facade.startReserveInteraction(1, 1, dec1)); // refused: Alice has it

		header("3. RETURN with a waiting queue", dec4);
		say(facade.startReturnInteraction(2, 1, dec4)); // refused: Bob is not the borrower
		say(facade.startReturnInteraction(1, 1, dec4)); // item -> RESERVED for Bob, Bob notified
		say(facade.startBorrowInteraction(3, 1, dec4)); // refused: Carol is not the head
		say(facade.startBorrowInteraction(2, 1, dec4)); // Bob borrows; Carol stays queued

		header("4. OVERDUE blocks borrowing (FR6)", dec10);
		say(facade.startBorrowInteraction(1, 3, dec10)); // refused: DVD overdue since Dec 8
		say(facade.startReturnInteraction(1, 2, dec10)); // empty queue -> AVAILABLE
		say(facade.startBorrowInteraction(1, 3, dec10)); // now allowed

		header("5. RESERVE an available item, then let the claim expire", dec10);
		say(facade.startReserveInteraction(1, 4, dec10)); // AVAILABLE -> RESERVED for Alice
		say(facade.startReserveInteraction(2, 4, dec10)); // Bob queues behind Alice
		say(facade.startBorrowInteraction(3, 4, dec10)); // refused: reserved for Alice
		say("-- Alice never picks it up; Dec 16 is past her Dec 15 deadline --");
		say(facade.expireClaims(dec16)); // Alice dropped, Bob notified
		say(facade.startBorrowInteraction(2, 4, dec16)); // Bob borrows

		System.out.println();
		System.out.println("=== FINAL STATE ===");
		for (Item item : catalog.getCompleteItemsList()) {
			System.out.println(item);
		}
		System.out.println("Available: " + ids(catalog.getAvailableItemsList()));
		System.out.println("Reserved:  " + ids(catalog.getReservedItemsList()));
		System.out.println("Borrowed:  " + ids(catalog.getBorrowedItemsList()));
	}

	private static void header(String title, LocalDate date) {
		System.out.println();
		System.out.println("--- " + title + " [" + date + "] ---");
	}

	private static void say(String message) {
		System.out.println(" > " + message);
	}

	private static String ids(java.util.List<Item> items) {
		StringBuilder sb = new StringBuilder("[");
		for (Item item : items) {
			if (sb.length() > 1) {
				sb.append(",");
			}
			sb.append(item.getItemID());
		}
		return sb.append("]").toString();
	}
}