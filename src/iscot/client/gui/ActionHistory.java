package iscot.client.gui;

import java.awt.BorderLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Painel com o histórico das ações tomadas por um atuador desde que foi
 * ligado, no formato "Lâmpada desligada - HH:MM:SS".
 */
public class ActionHistory extends JPanel {

	private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

	private final JTextArea texto = new JTextArea(6, 28);

	public ActionHistory() {
		super(new BorderLayout());
		setBorder(BorderFactory.createTitledBorder("Histórico de ações"));
		texto.setEditable(false);
		texto.setLineWrap(true);
		texto.setWrapStyleWord(true);
		add(new JScrollPane(texto), BorderLayout.CENTER);
	}

	/** Acrescenta uma ação ao histórico, com a hora atual. */
	public void addAction(String acao) {
		String linha = acao + " - " + LocalTime.now().format(FORMATO_HORA);
		System.out.println(linha);
		// a GUI só deve ser alterada na event-dispatch thread
		SwingUtilities.invokeLater(() -> texto.append(linha + "\n"));
	}
}
