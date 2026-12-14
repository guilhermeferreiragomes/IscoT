package iscot.client.deciders;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.orders.AreaVentilationOrderEvent;
import iscot.events.sensors.HumiditySensorEvent;

// Humidade do ar acima de 70% liga a ventilação; abaixo de 50% desliga
public class VentilationDecider extends Decider {

	public static final double LIGAR = 70;
	public static final double DESLIGAR = 50;

	private Boolean ultimoEstado = null;

	public VentilationDecider(Areas area) {
		super(area);
	}

	@Override
	protected String getDescription() {
		return "Decisor de ventilação";
	}

	@Override
	protected HighLevelOrderEvent decide(SensorEvent leitura) {
		if (!(leitura instanceof HumiditySensorEvent))
			return null;
		double h = ((HumiditySensorEvent) leitura).getHumidity();
		boolean ligar;
		if (h > LIGAR)
			ligar = true;
		else if (h < DESLIGAR)
			ligar = false;
		else
			return null;
		if (ultimoEstado != null && ultimoEstado == ligar)
			return null;
		ultimoEstado = ligar;
		return new AreaVentilationOrderEvent(ligar, getArea());
	}

	public static void main(String[] args) {
		launch(args, "VentilationDecider", area -> new VentilationDecider(area));
	}
}