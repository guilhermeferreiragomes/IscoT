package iscot.events;

import java.io.Serializable;

import iscot.enums.Areas;
import iscot.enums.Type;

public abstract class Event implements Serializable {

	private final Areas area;
	private final Type type;
	private int eventId = -1;

	protected Event(Areas area, Type type) {
		if (area == null || type == null)
			throw new IllegalArgumentException("A área e o tipo são obrigatórios.");
		this.area = area;
		this.type = type;
	}

	public Areas getArea() {
		return area;
	}

	public Type getType() {
		return type;
	}

	// Identificador atribuído pelo servidor quando o evento é publicado num tópico
	public int getEventId() {
		return eventId;
	}

	public void setEventId(int eventId) {
		this.eventId = eventId;
	}

	public String getTopicName() {
		return topicName(type, area);
	}

	public static String topicName(Type type, Areas area) {
		return type + "@" + area;
	}
}