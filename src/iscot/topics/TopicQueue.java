package iscot.topics;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import iscot.events.Event;

// FIFO de eventos e a lista dos seus subscritores
public class TopicQueue {

	private final String name;
	private final LinkedList<Event> events = new LinkedList<Event>();
	private final LinkedList<Subscriber> subscribers = new LinkedList<Subscriber>();

	private int currentEventId = -1;
	private ModifiedCountdownLatch currentLatch = null;
	private int nokCount = 0;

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
		notifyAll(); // acorda o TopicDispatcher, se estiver à espera de eventos
	}

	// Espera  até haver um evento e devolve-o, sem o remover
	public synchronized Event waitForHead() throws InterruptedException {
		while (events.isEmpty())
			wait();
		return events.getFirst();
	}

	public synchronized Event peekFirst() {
		if (events.isEmpty())
			return null;
		return events.getFirst();
	}

	public synchronized Event removeFirst() {
		if (events.isEmpty())
			return null;
		return events.removeFirst();
	}

	public synchronized int size() {
		return events.size();
	}

	public synchronized boolean isEmpty() {
		return events.isEmpty();
	}

	public synchronized void subscribe(Subscriber subscriber) {
		subscribers.add(subscriber);
	}

	public synchronized void unsubscribe(Subscriber subscriber) {
		subscribers.remove(subscriber);
	}

	public synchronized List<Subscriber> getSubscribers() {
		return new ArrayList<Subscriber>(subscribers);
	}

	public synchronized void startConsumption(int eventId, ModifiedCountdownLatch latch) {
		currentEventId = eventId;
		currentLatch = latch;
		nokCount = 0;
	}

	// confirmar evento
	public void confirm(int eventId, String status) {
		ModifiedCountdownLatch latch;
		synchronized (this) {
			if (currentLatch == null || eventId != currentEventId)
				return; // confirmação atrasada de um evento que já saiu da fila
			latch = currentLatch;
			if ("NOK".equals(status))
				nokCount++;
		}
		latch.countdown(); // fora do cadeado da fila: nunca seguramos dois cadeados ao mesmo tempo na mm thread
	}

	public synchronized int endConsumption() {
		currentEventId = -1;
		currentLatch = null;
		return nokCount;
	}
}