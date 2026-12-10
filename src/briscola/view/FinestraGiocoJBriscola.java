package briscola.view;

import java.awt.CardLayout;
import java.awt.Image;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 * Finestra principale dell'applicazione Swing per il gioco di Briscola.
 * <p>
 * Estende {@link JFrame} e utilizza un {@link CardLayout} per alternare le diverse
 * schermate dell'interfaccia ({@link PannelloMenu}, {@link PannelloProfilo} e
 * {@link PannelloGioco}) all'interno di un unico contenitore.
 */
public class FinestraGiocoJBriscola extends JFrame{
	
	private static final String TITOLO = "Gioco JBriscola"; 
	private final List<Image> icone= new ArrayList<>();

	private JPanel pannelloContenitore;
	private PannelloMenu pannelloMenu;
	private PannelloProfilo pannelloProfilo;
	private PannelloGioco pannelloGioco;
	
	/**
	 * Costruisce e configura la finestra principale, inizializzando i pannelli,
	 * il {@link CardLayout}, le dimensioni fisse (1024x800) e la visibilità.
	 */
	public FinestraGiocoJBriscola() {
		
		super(TITOLO);
		
		pannelloMenu= new PannelloMenu();
		pannelloProfilo= new PannelloProfilo();
		pannelloGioco= new PannelloGioco();
		
		// Inizializza il contenitore a schede registrando ciascun pannello con il proprio nome enum
		pannelloContenitore = new JPanel(new CardLayout()) {
			{
				
				add(pannelloMenu, Pannello.TipoPannello.MENU.name());
				add(pannelloProfilo, Pannello.TipoPannello.PROFILO.name());
				add(pannelloGioco, Pannello.TipoPannello.GIOCO.name());
				
			}
		};
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		impostaIcona();

		add(pannelloContenitore);

		/*
		 * le dimensioni della finestra sono settate al minimo necessario per mostrare
		 * interamente gli elementi da essa contenuti
		 */
		this.setResizable(false);
		setSize(1024,800);
		setLocationRelativeTo(null);
		
	}
	
	/**
	 * Carica l'icona della finestra in più dimensioni, così il sistema operativo
	 * usa quella più adatta (barra del titolo, barra delle applicazioni, Alt+Tab).
	 * Se un file non viene trovato viene semplicemente ignorato.
	 */
	private void impostaIcona() {
		for (int dim : new int[] {16, 32, 64, 256}) {
			URL url = getClass().getResource("/images/icona/icona" + dim + ".png");
			if (url != null) {
				icone.add(new ImageIcon(url).getImage());
			}
		}
		setIconImages(icone); // con lista vuota resta l'icona di default di Java
	}
	
	/**
	 * Porta in primo piano la schermata associata al nome indicato tramite {@link CardLayout}.
	 * 
	 * @param nome identificativo della schermata da mostrare (es. {@code Pannello.TipoPannello.GIOCO.name()})
	 */
	public void mostraSchermata(String nome) {
        ((CardLayout) pannelloContenitore.getLayout()).show(pannelloContenitore, nome);
    }
	

	/**
	 * Restituisce il pannello del menu principale.
	 * 
	 * @return l'istanza di {@link PannelloMenu}
	 */
	public PannelloMenu getPannelloMenu() {
		return pannelloMenu;
	}

	/**
	 * Restituisce il pannello del profilo giocatore.
	 * 
	 * @return l'istanza di {@link PannelloProfilo}
	 */
	public PannelloProfilo getPannelloProfilo() {
		return pannelloProfilo;
	}

	/**
	 * Restituisce il pannello di gioco.
	 * 
	 * @return l'istanza di {@link PannelloGioco}
	 */
	public PannelloGioco getPannelloGioco() {
		return pannelloGioco;
	}
	

}
