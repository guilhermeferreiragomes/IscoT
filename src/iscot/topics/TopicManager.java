package iscot.topics;

import java.util.LinkedList;

import iscot.events.Event;

// O conjunto de todos os tópicos. 
//Cada tópico novo arranca o seu TopicDispatcher.
public class TopicManager {

	private final LinkedList<TopicQueue> topics = new LinkedList<TopicQueue>();
	private int nextEventId = 1;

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
			new TopicDispatcher(queue).start();
		}
		return queue;
	}

	public synchronized void put(Event event) {
		event.setEventId(nextEventId++);
		getOrCreateTopic(event.getTopicName()).publish(event);
	}

	public synchronized void subscribe(String topicName, Subscriber subscriber) {
		getOrCreateTopic(topicName).subscribe(subscriber);
	}

	public synchronized void unsubscribe(String topicName, Subscriber subscriber) {
		TopicQueue queue = getTopic(topicName);
		if (queue != null)
			queue.unsubscribe(subscriber);
	}

	public void confirm(String topicName, int eventId, String status) {
		TopicQueue queue = getTopic(topicName);
		if (queue != null)
			queue.confirm(eventId, status);
	}
}