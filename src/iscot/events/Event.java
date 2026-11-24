package iscot.events;

import java.io.Serializable;

import iscot.enums.Areas;
import iscot.enums.Type;

public abstract class Event implements Serializable {

	private final Areas area;
	private final Type type;
	private static final long serialVersionUID = 1L;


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

	public String getTopicName() {
		return type + "@" + area;
	}
}
