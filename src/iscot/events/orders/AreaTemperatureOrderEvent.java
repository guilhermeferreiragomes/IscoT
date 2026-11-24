package iscot.events.orders;

import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.events.HighLevelOrderEvent;

public class AreaTemperatureOrderEvent extends HighLevelOrderEvent {

	private final AirConditioningMode mode;
	private final double temperature;

	public AreaTemperatureOrderEvent(AirConditioningMode mode, double temperature, Areas area) {
		super(area);
		if (mode == null) {
			throw new IllegalArgumentException("O modo é obrigatório.");
		}
		if (mode != AirConditioningMode.Desligado && (temperature < 16 || temperature > 30)) {
			throw new IllegalArgumentException("A temperatura deve estar entre 16 e 30 °C.");
		}
		this.mode = mode;
		this.temperature = temperature;
	}

	public AirConditioningMode getMode() {
		return mode;
	}

	public double getTemperature() {
		return temperature;
	}

	@Override
	public String toString() {
		return "AreaTemperatureOrderEvent [mode=" + mode + ", temperature=" + temperature + ", area=" + getArea()
				+ ", getType()=" + getType() + "]";
	}
}
