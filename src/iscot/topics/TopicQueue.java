package iscot.topics;

import java.util.LinkedList;

import iscot.events.Event;

public class TopicQueue {

	private final String name;
	private final LinkedList<Event> events = new LinkedList<Event>();

	public TopicQueue(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public synchronized void publish(Event event) {
		if (!event.getTopicName().equals(name)) {
			throw new IllegalArgumentException("O evento pertence ao tópico " + event.getTopicName() + ", não ao " + name);
		}
		events.add(event);
	}

	public synchronized Event peekFirst() {
		if (events.isEmpty()) {
			return null;
		}
		return events.getFirst();
	}

	public synchronized Event removeFirst() {
		if (events.isEmpty()) {
			return null;
		}
		return events.removeFirst();
	}

	public synchronized int size() {
		return events.size();
	}

	public synchronized boolean isEmpty() {
		return events.isEmpty();
	}
}
