package iscot.topics;

import java.util.List;

import iscot.events.Event;

// Uma thread por tópico
public class TopicDispatcher extends Thread {

	public static final int WAIT_PERIOD = 5000; // ms

	private final TopicQueue queue;

	public TopicDispatcher(TopicQueue queue) {
		this.queue = queue;
	}

	@Override
	public void run() {
		try {
			while (true) {
				Event head = queue.waitForHead();
				List<Subscriber> subscribers = queue.getSubscribers();

				ModifiedCountdownLatch latch = new ModifiedCountdownLatch(subscribers.size());
				queue.startConsumption(head.getEventId(), latch);

				for (Subscriber s : subscribers) {
					if (!s.deliver(head))
						latch.countdown(); // cliente já desligado: não vale a pena esperar por ele
				}

				latch.await(WAIT_PERIOD);
				int nok = queue.endConsumption();
				queue.removeFirst();

				if (subscribers.isEmpty())
					System.out.println("[" + queue.getName() + "] evento " + head.getEventId() + " descartado: sem subscritores");
				else if (latch.getCount() > 0)
					System.out.println("[" + queue.getName() + "] evento " + head.getEventId() + " removido por tempo esgotado ("
							+ latch.getCount() + " confirmações em falta)");
				else if (nok > 0)
					System.out.println("[" + queue.getName() + "] evento " + head.getEventId() + " consumido, com " + nok
							+ " confirmações NOK");
				else
					System.out.println("[" + queue.getName() + "] evento " + head.getEventId() + " consumido por todos ("
							+ subscribers.size() + ")");
			}
		} catch (InterruptedException e) {
			// servidor a terminar
		}
	}
}