package briscola.view;

import java.awt.*;
import java.util.Observer;

import javax.swing.*;
import javax.swing.border.*;

@SuppressWarnings("deprecation")
public abstract class Pannello extends JPanel implements Observer { // integrare questa classe per renderla la "fabbrica" dei pannelli per mantenere stesso stile
	
	public enum TipoPannello {
		MENU, PROFILO, GIOCO
	}
	
	private Image backgroundImage;
	
	public Pannello(){
		
		setImage("/images/sfondo.png");
		
	}
	
	public Pannello( String pathSfondo) {
		
		setImage(pathSfondo);
		
	}
	
	public void setImage(String percorsoImage) {
		
		try {
			ImageIcon image=  new ImageIcon(getClass().getResource(percorsoImage));
			this.backgroundImage= image.getImage();
			repaint();
		} catch (Exception e) {
			System.err.println("Impossibile caricare l'immagine di sfondo: " + percorsoImage);
			this.backgroundImage = null;
		}
		
	}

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

		Border padding = BorderFactory.createEmptyBorder(15, 20, 15, 20);

		return BorderFactory.createCompoundBorder(bordoTitolo, padding);
	}
	
	
	@Override
	protected void paintComponent(Graphics g) { 
		super.paintComponent(g);
		
		if (backgroundImage != null) {
			// Disegna l'immagine ridimensionandola dinamicamente in base alla dimensione del pannello
			g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
		}
		
	}
	
	
	
}
