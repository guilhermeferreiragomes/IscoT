package iscot.client.deciders;

import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.orders.AreaTemperatureOrderEvent;
import iscot.events.sensors.TemperatureSensorEvent;

// Acima de 26 °C liga o ar condicionado em Frio; abaixo de 16 °C em Aquecimento; entre os dois desliga
public class TemperatureDecider extends Decider {

	public static final double QUENTE = 26;
	public static final double FRIO = 16;
	public static final double ALVO = 22;

	private AirConditioningMode ultimoModo = null;

	public TemperatureDecider(Areas area) {
		super(area);
	}

	@Override
	protected String getDescription() {
		return "Decisor de temperatura";
	}

	@Override
	protected HighLevelOrderEvent decide(SensorEvent leitura) {
		if (!(leitura instanceof TemperatureSensorEvent))
			return null;
		double t = ((TemperatureSensorEvent) leitura).getTemperature();
		AirConditioningMode modo;
		if (t > QUENTE)
			modo = AirConditioningMode.Frio;
		else if (t < FRIO)
			modo = AirConditioningMode.Aquecimento;
		else
			modo = AirConditioningMode.Desligado;
		if (modo == ultimoModo)
			return null;
		ultimoModo = modo;
		return new AreaTemperatureOrderEvent(modo, ALVO, getArea());
	}

	public static void main(String[] args) {
		launch(args, "TemperatureDecider", area -> new TemperatureDecider(area));
	}
}