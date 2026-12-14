package iscot.events;

import java.io.Serializable;

// message, deviceId, status ("OK"/"NOK").
public class ReceptionConfirmationMessage implements Serializable {

	public static final String OK = "OK";
	public static final String NOK = "NOK";

	private final String message;
	private final int deviceId;
	private final String status;
	private final int eventId;

	public ReceptionConfirmationMessage(String message, int deviceId, String status, int eventId) {
		this.message = message;
		this.deviceId = deviceId;
		this.status = status;
		this.eventId = eventId;
	}

	public String getMessage() {
		return message;
	}

	public int getDeviceId() {
		return deviceId;
	}

	public String getStatus() {
		return status;
	}

	public int getEventId() {
		return eventId;
	}

	@Override
	public String toString() {
		return "ReceptionConfirmationMessage [message=" + message + ", deviceId=" + deviceId + ", status=" + status
				+ ", eventId=" + eventId + "]";
	}
}