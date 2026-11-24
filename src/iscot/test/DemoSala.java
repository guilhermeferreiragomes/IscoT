package iscot.test;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.actuators.Light;
import iscot.client.deciders.LightingDecider;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.events.orders.AreaLightingOrderEvent;
import iscot.events.sensors.LightSensorEvent;
import iscot.topics.TopicManager;
import iscot.topics.TopicQueue;

/**
 * Demo da fase 1: a sala com 1 sensor, 1 decisor e 2 lâmpadas, tudo no
 * mesmo programa e sem rede. As mensagens passam todas pelos tópicos,
 * como vai acontecer no servidor a partir da fase 3.
 */
public class DemoSala {

	public static void main(String[] args) {
		Areas sala = Areas.LivingRoom;

		// estrutura de tópicos
		TopicManager topicos = new TopicManager();

		// o decisor: liga as luzes abaixo de 500 lux
		LightingDecider decisor = new LightingDecider(sala, 500);

		// os atuadores: duas lâmpadas na sala
		Light teto = new Light(sala, "Teto");
		Light candeeiro = new Light(sala, "Candeeiro");
		teto.open(500, 100);
		candeeiro.open(900, 100);

		// o sensor: cada vez que o slider muda, corre o fluxo completo
		SensorControl sensor = new SensorControl("☀", "Luminosidade - " + sala, "lux",
				0, 1000, 1, 500,
				valor -> {
					// 1. o sensor publica a leitura
					LightSensorEvent leitura = new LightSensorEvent(valor, sala);
					topicos.put(leitura);
					System.out.println("Sensor publicou: " + leitura + " -> " + leitura.getTopicName());

					// 2. o decisor consome a leitura e, se for preciso, publica uma ordem
					TopicQueue leituras = topicos.getTopic(leitura.getTopicName());
					LightSensorEvent lida = (LightSensorEvent) leituras.removeFirst();
					AreaLightingOrderEvent ordem = decisor.decide(lida);
					if (ordem == null) {
						System.out.println("Decisor: nada a mudar");
						return;
					}
					topicos.put(ordem);
					System.out.println("Decisor publicou: " + ordem + " -> " + ordem.getTopicName());

					// 3. as lâmpadas leem a ordem à cabeça (sem a tirar)...
					TopicQueue ordens = topicos.getTopic(ordem.getTopicName());
					AreaLightingOrderEvent cabeca = (AreaLightingOrderEvent) ordens.peekFirst();
					teto.handleOrder(cabeca);
					candeeiro.handleOrder(cabeca);

					// 4. ...e só depois de TODAS a lerem é que sai da fila
					ordens.removeFirst();
				});

		JFrame janela = new JFrame("Sensor de luz em " + sala);
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		JPanel painel = new JPanel(new BorderLayout());
		painel.add(sensor, BorderLayout.CENTER);
		janela.setContentPane(painel);
		janela.pack();
		janela.setLocation(100, 100);
		janela.setVisible(true);
	}
}
