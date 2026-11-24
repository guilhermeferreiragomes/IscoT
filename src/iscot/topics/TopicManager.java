package iscot.topics;

import java.util.LinkedList;

import iscot.events.Event;

public class TopicManager {

	private final LinkedList<TopicQueue> topics = new LinkedList<TopicQueue>();

	public synchronized TopicQueue getTopic(String name) {
		for (TopicQueue t : topics) {
			if (t.getName().equals(name)) {
				return t;
			}
		}
		return null;
	}

	public synchronized TopicQueue getOrCreateTopic(String name) {
		TopicQueue queue = getTopic(name);
		if (queue == null) {
			queue = new TopicQueue(name);
			topics.add(queue);
		}
		return queue;
	}

	public synchronized void put(Event event) {
		TopicQueue queue = getOrCreateTopic(event.getTopicName());
		queue.publish(event);
	}
}
