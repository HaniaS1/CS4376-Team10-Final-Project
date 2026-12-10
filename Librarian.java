package cs4376;


public class Librarian implements LibraryUser {
	// attributes
	private final int librarianID;
	private final String email;
	private final String password;

	// constructor
	public Librarian(int librarianID, String email, String password) {
		this.librarianID = librarianID;
		this.email = email;
		this.password = password;
	}

	public int getLibrarianID() {
		return librarianID;
	}

	public String getEmail() {
		return email;
	}

	// Assisted borrow/reserve (borrowForMember, reserveForMember) are not part
	// of this partial implementation.
}
