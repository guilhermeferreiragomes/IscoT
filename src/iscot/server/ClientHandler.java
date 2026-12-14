package iscot.server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.HighLevelOrderEvent;
import iscot.events.ReceptionConfirmationMessage;
import iscot.events.RegistrationEvent;
import iscot.events.SensorEvent;
import iscot.topics.Subscriber;
import iscot.topics.TopicManager;

// Thread dedicada a um cliente.
// Lê tudo o que o cliente envia (registo, eventos, confirmações).
// Os eventos dos tópicos subscritos chegam-lhe através do TopicDispatcher, que chama deliver().
public class ClientHandler extends Thread implements Subscriber {

	private final Socket socket;
	private final TopicManager tm;
	private final IdGenerator idGenerator;
	private ObjectOutputStream out;
	private ObjectInputStream in;

	private int clientId = -1;
	private String subscribedTopic = null;

	public ClientHandler(Socket socket, TopicManager tm, IdGenerator idGenerator) {
		this.socket = socket;
		this.tm = tm;
		this.idGenerator = idGenerator;
	}

	@Override
	public int getClientId() {
		return clientId;
	}

	// O canal de saída é usado por duas threads (esta e o TopicDispatcher),
	// por isso as escritas são feitas em exclusão mútua.
	private synchronized void send(Object obj) throws IOException {
		out.writeObject(obj);
		out.reset(); // limpa a cache do canal: cada evento é enviado como objeto novo
	}

	@Override
	public boolean deliver(Event event) {
		try {
			send(event);
			return true;
		} catch (IOException e) {
			return false;
		}
	}

	@Override
	public void run() {
		try {
			out = new ObjectOutputStream(socket.getOutputStream());
			in = new ObjectInputStream(socket.getInputStream());

			Object obj = in.readObject();
			if (!(obj instanceof RegistrationEvent)) {
				System.out.println("O primeiro evento não é um registo: " + obj);
				return;
			}

			RegistrationEvent registo = (RegistrationEvent) obj;
			Type tipo = registo.getType();
			Areas area = registo.getArea();
			if (tipo != Type.SENSOR && tipo != Type.DECIDER && tipo != Type.ACTUATOR) {
				send(-1);
				System.out.println("Registo recusado: " + registo);
				return;
			}

			clientId = idGenerator.nextId();
			send(clientId);
			System.out.println("Cliente " + clientId + " registado: " + registo);

			// Decisores consomem eventos de sensores; atuadores consomem ordens de decisores.
			if (tipo == Type.DECIDER)
				subscribedTopic = Event.topicName(Type.SENSOR, area);
			else if (tipo == Type.ACTUATOR)
				subscribedTopic = Event.topicName(Type.DECIDER, area);
			if (subscribedTopic != null) {
				tm.subscribe(subscribedTopic, this);
				System.out.println("Cliente " + clientId + " subscreveu " + subscribedTopic);
			}

			while (true) {
				Object recebido = in.readObject();
				if (recebido instanceof ReceptionConfirmationMessage) {
					ReceptionConfirmationMessage c = (ReceptionConfirmationMessage) recebido;
					if (subscribedTopic != null)
						tm.confirm(subscribedTopic, c.getEventId(), c.getStatus());
					System.out.println("Cliente " + clientId + " confirmou o evento " + c.getEventId() + ": " + c.getStatus());
				} else if (recebido instanceof Event) {
					Event evento = (Event) recebido;
					if (canPublish(tipo, area, evento)) {
						tm.put(evento);
						System.out.println("Cliente " + clientId + " publicou em " + evento.getTopicName() + ": " + evento);
					} else {
						System.out.println("Cliente " + clientId + " enviou um evento que não pode publicar: " + evento);
					}
				}
			}
		} catch (EOFException e) {
			System.out.println("Cliente " + clientId + " desligou-se");
		} catch (IOException | ClassNotFoundException e) {
			System.out.println("Ligação ao cliente " + clientId + " terminada: " + e.getMessage());
		} finally {
			if (subscribedTopic != null)
				tm.unsubscribe(subscribedTopic, this);
			try {
				socket.close();
			} catch (IOException e) {
			}
		}
	}

	// Sensores só publicam leituras e decisores só publicam ordens, sempre da sua área.
	private boolean canPublish(Type tipo, Areas area, Event evento) {
		if (evento.getArea() != area)
			return false;
		if (tipo == Type.SENSOR)
			return evento instanceof SensorEvent;
		if (tipo == Type.DECIDER)
			return evento instanceof HighLevelOrderEvent;
		return false;
	}
}