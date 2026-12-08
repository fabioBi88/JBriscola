package briscola.view;

import java.awt.*;
import java.util.Observer;

import javax.swing.*;
import javax.swing.border.*;

/**
 * Classe base astratta per le schermate dell'interfaccia di gioco in Swing.
 * <p>
 * Estende {@link JPanel} e implementa {@link Observer} per reagire agli aggiornamenti
 * provenienti dal modello osservato. Fornisce una gestione condivisa dell'immagine
 * di sfondo ridimensionata dinamicamente, metodi di supporto per creare pulsanti
 * e bordi titolati uniformi, e l'enumerazione {@link TipoPannello} usata per il
 * cambio schermata.
 */
@SuppressWarnings("deprecation")
public abstract class Pannello extends JPanel implements Observer { 
	
	/**
	 * enum annidato(static per definizione)
	 * Identifica le schermate principali gestite dalla finestra dell'applicazione.
	 */
	public enum TipoPannello {
		MENU, PROFILO, GIOCO
	}
	
	private Image backgroundImage;
	
	/**
	 * Costruisce un pannello caricando l'immagine di sfondo predefinita
	 */
	public Pannello(){
		
		setImage("/images/sfondo.png");
		
	}
	
	/**
	 * Costruisce un pannello caricando un'immagine di sfondo personalizzata 
	 * @param pathSfondo percorso della risorsa immagine nel classpath
	 */
	public Pannello( String pathSfondo) {
		
		setImage(pathSfondo);
		
	}
	
	/**
	 * Carica un'immagine di sfondo dalle risorse del classpath, aggiorna lo stato
     * interno e richiede il ridisegno del pannello. Se il caricamento fallisce,
     * imposta {@code backgroundImage} a {@code null} e registra l'errore su
     * {@code System.err}.
     *
     * @param percorsoImage percorso della risorsa immagine nel classpath
     */
	public void setImage(String percorsoImage) {
	    java.net.URL url = getClass().getResource(percorsoImage);
	    if (url == null) {
	    	// Stampa il messaggio sullo stream degli errori (evidenziato in rosso nella console) senza bloccare l'esecuzione
	    	System.err.println("Impossibile caricare l'immagine di sfondo: " + percorsoImage);
	        this.backgroundImage = null;
	        repaint();
	        return;
	    }
	    this.backgroundImage = new ImageIcon(url).getImage();
	    repaint();
	}
	/**
	 * Crea un pulsante {@link JButton} con stile uniforme (font, dimensione preferita,
	 * sfondo bianco e bordo di focus disattivato).
	 * 
	 * @param testo etichetta visualizzata sul pulsante
	 * @return il pulsante configurato
	 */
	protected JButton creaBottoneStilizzato(String testo) {
        JButton b = new JButton(testo);
        
        b.setFont(new Font("Arial", Font.PLAIN, 18));
        b.setPreferredSize(new Dimension(180, 45));
        b.setFocusPainted(false);
        b.setBackground(Color.WHITE);
        
        return b;
    }
	
	/**
	 * Crea un bordo composto con angoli arrotondati, titolo formattato e spaziatura interna,
	 * utile per uniformare lo stile dei riquadri nelle sottoclassi.
	 * 
	 * @param titolo il testo da visualizzare nell'intestazione del bordo
	 * @return il {@link Border} composto pronto per essere applicato a un componente
	 */
	protected Border creaBordoSezione(String titolo) {
		return creaBordoSezione(titolo, 18, 15, 20);
	}
	
	/**
     * Crea un bordo composto con angoli arrotondati, titolo formattato e spaziatura
     * interna personalizzabile.
     *
     * @param titolo   il testo da visualizzare nell'intestazione del bordo
     * @param fontSize dimensione del font richiesta per l'intestazione
     * @param padV     spaziatura interna verticale richiesta
     * @param padH     spaziatura interna orizzontale richiesta
     * @return il {@link Border} composto pronto per essere applicato a un componente
     */
	protected Border creaBordoSezione(String titolo, int fontSize, int padV, int padH) {
		Border linea = BorderFactory.createLineBorder(new Color(160, 175, 190), 2, true);

		TitledBorder bordoTitolo = BorderFactory.createTitledBorder(
				linea,
				" " + titolo + " ",
				TitledBorder.LEFT,
				TitledBorder.TOP,
				new Font("Arial", Font.BOLD, 18),
				new Color(35, 55, 75)
		);

		Border padding = BorderFactory.createEmptyBorder(padV, padH, padV, padH);

		return BorderFactory.createCompoundBorder(bordoTitolo, padding);
	}
	
	/**
	 * Crea un pannello con layout assegnato e sfondo trasparente.
	 * 
	 * @param layout layout manager da applicare al pannello
	 * @return il pannello trasparente creato
	 */
	protected JPanel creaPannelloTrasparente(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false); 
        return panel;
    }
	
	/**
	 * Disegna il componente e, se presente, adatta l'immagine di sfondo alle
	 * dimensioni correnti del pannello.
	 */
	@Override
	protected void paintComponent(Graphics g) { 
		super.paintComponent(g);
		
		if (backgroundImage != null) {
			// Disegna l'immagine ridimensionandola dinamicamente in base alla dimensione del pannello
			g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
		}
		
	}
	
	
	
}
