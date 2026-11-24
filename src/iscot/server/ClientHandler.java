package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.events.RegistrationEvent;
import iscot.topics.TopicManager;

public class ClientHandler extends Thread {
	
	private final Socket socket;
	private final TopicManager tm;
	private ObjectOutputStream out;
	private ObjectInputStream in;
	
	public ClientHandler(Socket socket, TopicManager tm) {
		this.socket = socket;
		this.tm = tm;
	}
	
	@Override
	public void run() {
		try {
			out = new ObjectOutputStream(socket.getOutputStream());
			in = new ObjectInputStream(socket.getInputStream());
			
			Object obj = in.readObject();
			
			if(obj instanceof RegistrationEvent) {
				RegistrationEvent registo = (RegistrationEvent) obj;
				System.out.println("Novo cliente registado: " + registo);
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
