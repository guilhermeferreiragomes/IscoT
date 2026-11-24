package iscot;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import iscot.server.ClientHandler;
import iscot.topics.TopicManager;

public class IscoTServer {
	
	public static final int PORTO = 8080;
	public final TopicManager tm = new TopicManager();
	
	private void startServing() throws IOException {
		ServerSocket ss = new ServerSocket(PORTO);
		System.out.println("Servido à espera no porto: " + PORTO);
		try {
			while(true) {
				Socket socket = ss.accept();
				System.out.println("Novo cliente ligado: " + socket);
				new ClientHandler(socket, tm).start();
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
