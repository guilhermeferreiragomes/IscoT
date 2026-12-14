package iscot.client.deciders;

import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.orders.AreaLightingOrderEvent;
import iscot.events.sensors.LightSensorEvent;

// Abaixo de 500 lux liga as luzes da área; acima, desliga
public class LightingDecider extends Decider {

	public static final double LIMIAR = 500;

	private Boolean ultimoEstado = null;

	public LightingDecider(Areas area) {
		super(area);
	}

	@Override
	protected String getDescription() {
		return "Decisor de iluminação";
	}

	@Override
	protected HighLevelOrderEvent decide(SensorEvent leitura) {
		if (!(leitura instanceof LightSensorEvent))
			return null;
		boolean ligar = ((LightSensorEvent) leitura).getLight() < LIMIAR;
		if (ultimoEstado != null && ultimoEstado == ligar)
			return null;
		ultimoEstado = ligar;
		return new AreaLightingOrderEvent(ligar, getArea());
	}

	public static void main(String[] args) {
		launch(args, "LightingDecider", area -> new LightingDecider(area));
	}
}