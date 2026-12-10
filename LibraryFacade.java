package cs4376;

import java.time.LocalDate;
import java.util.LinkedList;

/**
 * Controller: coordinates the non-UI objects. Every transaction updates the
 * Item, the LibraryMember and the ItemCatalog in one place, in a fixed order.
 */
public class LibraryFacade {
	private LibraryUser currentUser;
	private final MemberList memberList;
	private final ItemCatalog catalog;
	private final NotificationSystem notifier;

	public LibraryFacade(MemberList memberList, ItemCatalog catalog, NotificationSystem notifier) {
		this.memberList = memberList;
		this.catalog = catalog;
		this.notifier = notifier;
	}

	public String startBorrowInteraction(int memberID, int itemID, LocalDate today) {
		LibraryMember member = memberList.findMember(memberID);
		if (member == null) {
			return "Borrow refused: unknown member " + memberID;
		}
		Item item = catalog.findItemByID(itemID);
		if (item == null) {
			return "Borrow refused: unknown item " + itemID;
		}
		currentUser = member;

		if (!member.canBorrow(today)) {
			return "Borrow refused: member " + memberID + " has overdue items";
		}
		if (!item.canBeBorrowedBy(member)) {
			if (item.getAvailabilityStatus() == AvailabilityStatus.RESERVED) {
				return "Borrow refused: item " + itemID + " is reserved for another member";
			}
			return "Borrow refused: item " + itemID + " is already borrowed";
		}

		boolean wasReservedByMember = item.isInQueue(member);
		item.borrow(member, today);
		member.addToBorrow(item);
		if (wasReservedByMember) {
			member.removeFromReserve(item);
		}
		catalog.refile(item);
		return "Borrow OK: member " + memberID + " borrowed item " + itemID + ", due " + item.getDueDate();
	}

	public String startReturnInteraction(int memberID, int itemID, LocalDate today) {
		LibraryMember member = memberList.findMember(memberID);
		if (member == null) {
			return "Return refused: unknown member " + memberID;
		}
		Item item = catalog.findItemByID(itemID);
		if (item == null) {
			return "Return refused: unknown item " + itemID;
		}
		currentUser = member;

		if (item.getBorrower() != member) {
			return "Return refused: member " + memberID + " does not have item " + itemID;
		}

		item.returnItem(today);
		member.removeFromBorrow(item);
		catalog.refile(item);

		LibraryMember next = item.getQueueHead();
		if (next == null) {
			return "Return OK: item " + itemID + " is now " + item.getAvailabilityStatus();
		}
		notifier.notifyMember(next.getMemberID());
		return "Return OK: item " + itemID + " is now " + item.getAvailabilityStatus() + " for member "
				+ next.getMemberID() + " until " + item.getClaimDeadline();
	}

	public String startReserveInteraction(int memberID, int itemID, LocalDate today) {
		LibraryMember member = memberList.findMember(memberID);
		if (member == null) {
			return "Reserve refused: unknown member " + memberID;
		}
		Item item = catalog.findItemByID(itemID);
		if (item == null) {
			return "Reserve refused: unknown item " + itemID;
		}
		currentUser = member;

		if (item.getBorrower() == member) {
			return "Reserve refused: member " + memberID + " already has item " + itemID;
		}
		if (item.isInQueue(member)) {
			return "Reserve refused: member " + memberID + " is already in the queue for item " + itemID;
		}

		item.addToReserveQueue(member, today);
		member.addToReserve(item);
		catalog.refile(item);
		return "Reserve OK: member " + memberID + " reserved item " + itemID + " (item is now "
				+ item.getAvailabilityStatus() + ")";
	}

	/**
	 * FR7 / NFR5: drops any queue head that missed the pickup deadline and
	 * passes the claim (and a notification) to the next member.
	 */
	public String expireClaims(LocalDate today) {
		StringBuilder report = new StringBuilder();
		for (Item item : new LinkedList<Item>(catalog.getCompleteItemsList())) {
			LibraryMember dropped = item.expireClaim(today);
			if (dropped == null) {
				continue;
			}
			dropped.removeFromReserve(item);
			catalog.refile(item);
			report.append("Claim expired: member ").append(dropped.getMemberID()).append(" lost item ")
					.append(item.getItemID());
			LibraryMember next = item.getQueueHead();
			if (next == null) {
				report.append(" (item is now ").append(item.getAvailabilityStatus()).append(")\n");
			} else {
				notifier.notifyMember(next.getMemberID());
				report.append(" -> now held for member ").append(next.getMemberID()).append(" until ")
						.append(item.getClaimDeadline()).append("\n");
			}
		}
		return report.length() == 0 ? "No claims expired." : report.toString().trim();
	}

	// Part of the DCD but outside this partial implementation
	public String startSearchInteraction() {
		return "Search is not implemented in this partial build.";
	}

	public String startLoginInteraction() {
		return "Login is not implemented in this partial build.";
	}

	public LibraryUser getCurrentUser() {
		return currentUser;
	}
}