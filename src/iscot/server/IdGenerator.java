package iscot.server;

public class IdGenerator {
	
	private int proxId = 1;
	
	public synchronized int nextId() {
		int idAtual = proxId;   // guarda o atual (1, depois 2, ...)
		proxId++;               // avança o contador para o próximo cliente
		return idAtual;
	}}

}
