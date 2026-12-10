package briscola.view;

import java.awt.*;
import java.util.Observable;

import javax.swing.*;

/**
 * Pannello del menu principale di JBriscola.
 * <p>
 * Mostra il titolo del gioco e i pulsanti per avviare una partita o aprire il profilo.
 */
public class PannelloMenu extends Pannello{
	
	private JLabel titolo;
	private JButton profilo;
	private JButton gioca;
	
	/**
	 * Costruisce il menu principale disponendo titolo e pulsanti tramite {@link GridBagLayout}.
	 */
	public PannelloMenu() {
		
		titolo= new JLabel("JBriscola");
		profilo= creaBottoneStilizzato("Profilo");
		gioca= creaBottoneStilizzato("Gioca");
		
		setLayout(new GridBagLayout());
		titolo.setFont(new Font("Arial", Font.BOLD, 40));
		
		GridBagConstraints gbc= new GridBagConstraints();
		gbc.gridx= 0;
		
		// TITOLO
		gbc.gridy= 0;
		gbc.weighty= 1;
		gbc.anchor= GridBagConstraints.NORTH;
		gbc.insets= new Insets(30,0,0,0);
		
		add(titolo, gbc);
		
		// BOTTONE PROFILO
		gbc.gridy= 1;
		gbc.weighty= 0;
		gbc.anchor= GridBagConstraints.CENTER;
		gbc.insets= new Insets(10,0,10,0);
		
		add(profilo, gbc);
		
		
		// BOTTONE GIOCA
		gbc.gridy= 2;
		gbc.weighty= 1;
		gbc.anchor= GridBagConstraints.NORTH;
		gbc.insets= new Insets(10,0,10,0);
		
		
		add(gioca, gbc);
		
		
	}

	/**
	 * Restituisce l'etichetta del titolo
	 * 
	 * @return etichetta del titolo
	 */
	public JLabel getTitolo() {
		return titolo;
	}

	/**
	 * Restituisce il pulsante per accedere al profilo
	 * 
	 * @return pulsante Profilo
	 */
	public JButton getProfilo() {
		return profilo;
	}

	/**
	 * Restituisce il pulsante per per avviare una nuova partita.
	 * 
	 * @return pulsante Gioca
	 */
	public JButton getGioca() {
		return gioca;
	}

	/**
	 * Il menu principale non necessita di aggiornamenti reattivi dal modello di partita.
	 */
	@Override
	public void update(Observable o, Object arg) {
		// TODO Auto-generated method stub
		
	}
	
	

}
