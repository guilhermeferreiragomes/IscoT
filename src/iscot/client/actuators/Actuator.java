package iscot.client.actuators;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.ActionHistory;
import iscot.client.gui.ComponentState;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;

public abstract class Actuator {

	private final Areas area;
	private final String name;
	private final ActionHistory history = new ActionHistory();

	protected Actuator(Areas area, String name) {
		this.area = area;
		this.name = name;
	}

	public Areas getArea() {
		return area;
	}

	public String getName() {
		return name;
	}

	protected abstract ComponentState getIcon();

	protected abstract String getDeviceDescription();

	protected boolean isForThisArea(HighLevelOrderEvent order) {
		return order.getArea() == area;
	}

	protected void registerAction(String action) {
		history.addAction(action);
	}

	public void open(int x, int y) {
		String titulo = getDeviceDescription() + (name.isEmpty() ? "" : " (" + name + ")") + " em " + area;
		JFrame janela = new JFrame(titulo);
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JPanel painel = new JPanel(new BorderLayout());
		painel.add(getIcon(), BorderLayout.CENTER);
		painel.add(history, BorderLayout.SOUTH);
		janela.setContentPane(painel);
		janela.pack();
		janela.setLocation(x, y);
		janela.setVisible(true);
	}
}
