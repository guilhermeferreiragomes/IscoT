package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.ReceptionConfirmationMessage;
import iscot.events.RegistrationEvent;

public class ServerConnection {

	private final Socket socket;
	private final ObjectInputStream in;
	private final ObjectOutputStream out;
	private int deviceId = -1;

	public ServerConnection(String ip, int porto) throws IOException {
		socket = new Socket(ip, porto);
		in = new ObjectInputStream(socket.getInputStream());
		out = new ObjectOutputStream(socket.getOutputStream());
	}

	public int getDeviceId() {
		return deviceId;
	}

	private synchronized void write(Object obj) throws IOException {
		out.writeObject(obj);
		out.reset();
	}

	public int register(Type tipo, Areas area) throws IOException {
		write(new RegistrationEvent(tipo, area));
		int id;
		try {
			id = (Integer) in.readObject();
		} catch (ClassNotFoundException e) {
			throw new IOException("Resposta inválida do servidor");
		}
		if (id == -1)
			throw new IOException("Registo recusado pelo servidor");
		deviceId = id;
		return id;
	}

	public void send(Event event) throws IOException {
		write(event);
	}

	// Bloqueia até chegar um evento do servidor
	public Event receive() throws IOException {
		try {
			Object obj = in.readObject();
			if (obj instanceof Event)
				return (Event) obj;
			throw new IOException("Objeto inesperado recebido: " + obj);
		} catch (ClassNotFoundException e) {
			throw new IOException("Objeto de classe desconhecida recebido");
		}
	}

	public void confirm(Event event, String status) throws IOException {
		write(new ReceptionConfirmationMessage(event.toString(), deviceId, status, event.getEventId()));
	}

	public void close() {
		try {
			socket.close();
		} catch (IOException e) {
		}
	}
}