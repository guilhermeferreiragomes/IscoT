package iscot.topics;

public class ModifiedCountdownLatch {

	private int count;

	public ModifiedCountdownLatch(int count) {
		if (count < 0)
			throw new IllegalArgumentException("O contador não pode ser negativo.");
		this.count = count;
	}

	public synchronized void countdown() {
		if (count > 0) {
			count--;
			if (count == 0)
				notifyAll();
		}
	}

	public synchronized void await(int waitPeriod) throws InterruptedException {
		long limite = System.currentTimeMillis() + waitPeriod;
		while (count > 0) {
			long falta = limite - System.currentTimeMillis();
			if (falta <= 0)
				return; // tempo esgotado
			wait(falta);
		}
	}

	public synchronized int getCount() {
		return count;
	}
}