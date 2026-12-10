package cs4376;

/** Stub for the external notification service: prints to the console. */
public class NotificationSystem {
	public void notifyMember(int memberID) {
		System.out.println("   [Notification] Member " + memberID
				+ ": your reserved item is available for pickup.");
	}
}
