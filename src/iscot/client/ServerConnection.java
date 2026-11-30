package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.RegistrationEvent;

public class ServerConnection {

	private final Socket socket;
	private final ObjectInputStream in;
	private final ObjectOutputStream out;

	public ServerConnection(String ip, int porto) throws IOException {
		socket = new Socket(ip, porto);
		in = new ObjectInputStream(socket.getInputStream());
		out = new ObjectOutputStream(socket.getOutputStream());
	}

	public int register(Type tipo, Areas area) throws IOException {
		RegistrationEvent registo = new RegistrationEvent(tipo, area);
		out.writeObject(registo);
		int id;
		try {
			id = (Integer) in.readObject();
		} catch (ClassNotFoundException e) {
			throw new IOException("Resposta inválida do servidor");
		}
		if (id == -1)
			throw new IOException("Registo recusado pelo servidor");
		else
			return id;
	}
	
	public void send(Event event) throws IOException { // Event para dar para qualquer tipo de mensagem
		out.writeObject(event);						   // LightSensorEvent, AreaLightingOrderEvent, ...
	}

	public void close() {
		try {
			socket.close();
		} catch (IOException e) {
		}
	}

}
