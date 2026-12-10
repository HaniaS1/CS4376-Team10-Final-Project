package cs4376;

import java.time.LocalDate;
import java.util.LinkedList;

/** Knows which items the member has borrowed or reserved. */
public class LibraryMember implements LibraryUser {
	// attributes
	private final int memberID;
	private final String email;
	private final String password; // hashing/authentication is outside this partial build
	private final LinkedList<Item> borrowedList = new LinkedList<Item>();
	private final LinkedList<Item> reservedList = new LinkedList<Item>();

	// constructor
	public LibraryMember(int memberID, String email, String password) {
		this.memberID = memberID;
		this.email = email;
		this.password = password;
	}

	// access attributes
	public int getMemberID() {
		return memberID;
	}

	public String getEmail() {
		return email;
	}

	public LinkedList<Item> getBorrowedList() {
		return new LinkedList<Item>(borrowedList);
	}

	public LinkedList<Item> getReservedList() {
		return new LinkedList<Item>(reservedList);
	}

	// methods
	/** Returns every borrowed item that is past its due date. */
	public LinkedList<Item> checkForOverdue(LocalDate today) {
		LinkedList<Item> overdue = new LinkedList<Item>();
		for (Item item : borrowedList) {
			if (item.checkIfOverdue(today)) {
				overdue.add(item);
			}
		}
		return overdue;
	}

	/** FR6: a member with overdue items may not borrow. */
	public boolean canBorrow(LocalDate today) {
		return checkForOverdue(today).isEmpty();
	}

	public void addToBorrow(Item item) {
		borrowedList.add(item);
	}

	public void removeFromBorrow(Item item) {
		borrowedList.remove(item);
	}

	public void addToReserve(Item item) {
		reservedList.add(item);
	}

	public void removeFromReserve(Item item) {
		reservedList.remove(item);
	}

	@Override
	public String toString() {
		return "Member " + memberID + " (" + email + ")";
	}
}