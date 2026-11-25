package iscot.server;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import iscot.topics.TopicManager;

public class IscoTServer {
	
	public static final int PORTO = 8080;
	private final TopicManager tm = new TopicManager();
	private final IdGenerator idGenerator = new IdGenerator();
	
	
	private void startServing() throws IOException {
		ServerSocket ss = new ServerSocket(PORTO);
		System.out.println("Servidor à espera no porto: " + PORTO);
		try {
			while(true) {
				Socket socket = ss.accept();
				System.out.println("Novo cliente ligado: " + socket);
				new ClientHandler(socket, tm, idGenerator).start();
			}
		} finally {
			ss.close();
		}
	}

	public static void main(String[] args) {
		try {
			new IscoTServer().startServing();
		} catch (IOException e) {
			System.err.println("Erro no servidor: " + e.getMessage());
		}
	}
}
