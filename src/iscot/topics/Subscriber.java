package iscot.topics;

import iscot.events.Event;

public interface Subscriber {

	boolean deliver(Event event);

	int getClientId();
}