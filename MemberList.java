package cs4376;

import java.util.LinkedList;

public class MemberList {
	// attributes
	private final LinkedList<LibraryMember> listOfMembers = new LinkedList<LibraryMember>();

	// methods
	public void addMember(LibraryMember member) {
		listOfMembers.add(member);
	}

	public LibraryMember findMember(int memberID) {
		for (LibraryMember member : listOfMembers) {
			if (member.getMemberID() == memberID) {
				return member;
			}
		}
		return null;
	}
}