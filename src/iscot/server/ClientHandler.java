package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.RegistrationEvent;
import iscot.topics.TopicManager;

public class ClientHandler extends Thread {

	private final Socket socket;
	private final TopicManager tm;
	private ObjectOutputStream out;
	private ObjectInputStream in;
	private final IdGenerator idGenerator;

	public ClientHandler(Socket socket, TopicManager tm, IdGenerator idGenerator) {
		this.socket = socket;
		this.tm = tm;
		this.idGenerator = idGenerator;
	}

	@Override
	public void run() {
		try {
			out = new ObjectOutputStream(socket.getOutputStream());
			in = new ObjectInputStream(socket.getInputStream());

			Object obj = in.readObject();

			if (obj instanceof RegistrationEvent) {
				RegistrationEvent registo = (RegistrationEvent) obj;
				Type tipo = registo.getType();
				if (tipo == Type.SENSOR || tipo == Type.DECIDER || tipo == Type.ACTUATOR) {
					int id = idGenerator.nextId();
					out.writeObject(id); // envia o id ao cliente
					System.out.println("Cliente " + id + " registado: " + registo);

					while (true) { // enquanto a socket estiver ligada
						Object recebido = in.readObject();
						if (recebido instanceof Event) {
							Event evento = (Event) recebido;
							tm.put(evento);
							System.out.println("Cliente " + id + " publicou em " + evento.getTopicName() + ": " + evento);
						}
					}
				} else {
					out.writeObject(-1); // recusa
					System.out.println("Registo recusado: " + registo);
				}
			} else {
				System.out.println("O evento não é um registo: " + obj);
			}
		} catch (IOException | ClassNotFoundException e) {
			System.out.println("Ligação terminada: " + e.getMessage());
		} finally {
			try {
				socket.close();
			} catch (IOException e) {
			}
		}

	}

}
