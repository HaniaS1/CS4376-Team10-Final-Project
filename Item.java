package cs4376;

import java.time.LocalDate;
import java.util.LinkedList;

/**
 * Abstract Item: Information Expert for its own status, reserve queue,
 * borrower and dates. Type-specific behavior (loan period) is polymorphic.
 */
public abstract class Item {
	public static final int CLAIM_WINDOW_DAYS = 5; // NFR5 pickup window

	// attributes
	private final int itemID;
	private final String itemDescription;
	private final String author;
	private final String genre;
	private AvailabilityStatus availabilityStatus;
	private final LinkedList<LibraryMember> reserveQueue; // head holds the claim
	private LibraryMember borrower;
	private LocalDate dateBorrowed;
	private LocalDate dueDate;
	private int renewCounter;
	private LocalDate claimDeadline; // last day the queue head may pick up

	// constructor
	protected Item(int itemID, String itemDescription, String author, String genre) {
		this.itemID = itemID;
		this.itemDescription = itemDescription;
		this.author = author;
		this.genre = genre;
		this.availabilityStatus = AvailabilityStatus.AVAILABLE;
		this.reserveQueue = new LinkedList<LibraryMember>();
		this.borrower = null;
		this.dateBorrowed = null;
		this.dueDate = null;
		this.renewCounter = 0;
		this.claimDeadline = null;
	}

	// polymorphic behavior: each item type supplies its own loan period
	public abstract int getLoanPeriodDays();

	// access attributes
	public int getItemID() {
		return itemID;
	}

	public String getItemDescription() {
		return itemDescription;
	}

	public String getAuthor() {
		return author;
	}

	public String getGenre() {
		return genre;
	}

	public AvailabilityStatus getAvailabilityStatus() {
		return availabilityStatus;
	}

	public LibraryMember getBorrower() {
		return borrower;
	}

	public LocalDate getDateBorrowed() {
		return dateBorrowed;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public int getRenewCounter() {
		return renewCounter;
	}

	public LocalDate getClaimDeadline() {
		return claimDeadline;
	}

	public LibraryMember getQueueHead() {
		return reserveQueue.peekFirst();
	}

	public boolean isInQueue(LibraryMember member) {
		return reserveQueue.contains(member);
	}

	// methods
	public boolean checkIfOverdue(LocalDate today) {
		return dueDate != null && today.isAfter(dueDate);
	}

	/** AVAILABLE: anyone. RESERVED: only the queue head. BORROWED: nobody. */
	public boolean canBeBorrowedBy(LibraryMember member) {
		switch (availabilityStatus) {
		case AVAILABLE:
			return true;
		case RESERVED:
			return member == reserveQueue.peekFirst();
		default:
			return false;
		}
	}

	public void borrow(LibraryMember member, LocalDate today) {
		if (!canBeBorrowedBy(member)) {
			throw new IllegalStateException(
					"Item " + itemID + " cannot be borrowed by member " + member.getMemberID());
		}
		reserveQueue.remove(member);
		borrower = member;
		dateBorrowed = today;
		dueDate = today.plusDays(getLoanPeriodDays());
		availabilityStatus = AvailabilityStatus.BORROWED;
		claimDeadline = null;
		renewCounter = 0;
	}

	/** Empty queue -> AVAILABLE. Non-empty queue -> RESERVED for the head. */
	public void returnItem(LocalDate today) {
		borrower = null;
		dateBorrowed = null;
		dueDate = null;
		renewCounter = 0;
		if (reserveQueue.isEmpty()) {
			availabilityStatus = AvailabilityStatus.AVAILABLE;
			claimDeadline = null;
		} else {
			availabilityStatus = AvailabilityStatus.RESERVED;
			claimDeadline = today.plusDays(CLAIM_WINDOW_DAYS);
		}
	}

	/** An AVAILABLE item becomes RESERVED; a BORROWED item keeps its status. */
	public void addToReserveQueue(LibraryMember member, LocalDate today) {
		if (isInQueue(member)) {
			throw new IllegalStateException("Member " + member.getMemberID() + " is already in the queue");
		}
		reserveQueue.addLast(member);
		if (availabilityStatus == AvailabilityStatus.AVAILABLE) {
			availabilityStatus = AvailabilityStatus.RESERVED;
			claimDeadline = today.plusDays(CLAIM_WINDOW_DAYS);
		}
	}

	/**
	 * If the item is RESERVED and the head missed the pickup deadline, drops the
	 * head and passes the claim to the next member (or frees the item).
	 * Returns the dropped member, or null if nothing expired.
	 */
	public LibraryMember expireClaim(LocalDate today) {
		if (availabilityStatus != AvailabilityStatus.RESERVED || claimDeadline == null
				|| !today.isAfter(claimDeadline)) {
			return null;
		}
		LibraryMember dropped = reserveQueue.removeFirst();
		if (reserveQueue.isEmpty()) {
			availabilityStatus = AvailabilityStatus.AVAILABLE;
			claimDeadline = null;
		} else {
			claimDeadline = today.plusDays(CLAIM_WINDOW_DAYS);
		}
		return dropped;
	}

	@Override
	public String toString() {
		StringBuilder queue = new StringBuilder("[");
		for (LibraryMember m : reserveQueue) {
			if (queue.length() > 1) {
				queue.append(",");
			}
			queue.append(m.getMemberID());
		}
		queue.append("]");
		return "Item " + itemID + " [" + getClass().getSimpleName() + "] \"" + itemDescription + "\" status="
				+ availabilityStatus + ", borrower=" + (borrower == null ? "none" : borrower.getMemberID())
				+ ", due=" + (dueDate == null ? "-" : dueDate) + ", queue=" + queue
				+ (claimDeadline == null ? "" : ", claimDeadline=" + claimDeadline);
	}
}