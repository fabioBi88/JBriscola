package briscola.view;

import briscola.model.*;
import briscola.model.Partita.Stato;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Observable;
import java.util.Observer;
import javax.swing.*;
import javax.swing.border.Border;

/**
 * Pannello principale della schermata di gioco per la partita a Briscola.
 * <p>
 * Estende {@link Pannello} (e quindi {@link JPanel} e {@link Observer}) per mostrare
 * le carte dei giocatori, il mazzo, la briscola, le carte sul tavolo e i mazzetti
 * delle prese, aggiornandosi in base allo stato della {@link Partita} e gestendo
 * le animazioni grafiche tramite {@link GestoreAnimazioni}.
 */
public class PannelloGioco extends Pannello {

	// Bottoni per le carte dell'umano (Sud)
    private JButton[] bottoniCarteMano;
    private JLabel labelPreseNoi;
    
    // Label per le carte coperte dei BOT
    private JLabel[] labelCarteOvest; // Avversario 1 (Giocatore 1)
    private JLabel[] labelCarteNord;  // Compagno (Giocatore 2)
    private JLabel[] labelCarteEst;   // Avversario 2 (Giocatore 3)
    private JLabel labelPreseAvversari;
    
    // Label per le 4 carte giocate al centro del tavolo
    private JLabel[] labelCarteTavolo; // le carte sul tavolo
    private JLabel labelBriscola; // indica indica la briscola
    private JLabel labelStatoGioco; // indica il turno attuale e vincitore finale
    private JLabel labelMazzo;
    private JButton tornaAlMenu;
    private String messaggioVittoria;
    
    private boolean nascondiTerzaCarta;
    
    // Immagine standard per il retro delle carte giocate coperte
    private final ImageIcon iconaRetro;
    private final ImageIcon iconaRetroRuotata;
    
    private final GestoreAnimazioni gestoreAnimazioni;
    private final Border bordoNormale;
    private final Border bordoSpeciale;

    /**
     * Costruisce il pannello di gioco, carica le icone del dorso delle carte
     * inizializza la grafica e collega il gestore delle animazioni.
     */
    public PannelloGioco() {
       
    	setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Prima carica le risorse grafiche condivise
        this.iconaRetro = caricaIcona("retro", 70, 110);
        this.iconaRetroRuotata = caricaIcona("retro_ruotata", 110, 70);
        this.bordoNormale= BorderFactory.createEmptyBorder(3, 3, 3, 3);
        this.bordoSpeciale= BorderFactory.createLineBorder(new Color(255, 215, 0), 3);

        // 2. Costruisce tutti i pannelli e le JLabel (che usano iconaRetro)
        inizializzaInterfaccia();

        // 3. Solo a pannello completamente costruito passa 'this' al gestore animazioni
        this.gestoreAnimazioni = new GestoreAnimazioni(this);
        
    }

    /**
     * Crea e dispone tutti i pannelli e i componenti grafici del tavolo da gioco.
     */
    private void inizializzaInterfaccia() {
        // --- NORD CONTENITORE ---
        JPanel areaNord = creaPannelloTrasparente(new GridLayout(2, 1));
        this.add(areaNord, BorderLayout.NORTH);
        
        // Riga 1: Menu Nord
        JPanel panelMenuNord = creaPannelloTrasparente(new FlowLayout(FlowLayout.RIGHT));
        tornaAlMenu = creaBottoneStilizzato("MENU");
        panelMenuNord.add(tornaAlMenu);
        areaNord.add(panelMenuNord);
        
         // Riga 2: Contenitore centrato + griglia fissa a 3 slot per il compagno
        JPanel panelNord = creaPannelloTrasparente(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panelNord.setPreferredSize(new Dimension(0, 120)); // Riserva l'altezza della riga

        JPanel panelCarteNord = creaPannelloTrasparente(new GridLayout(1, 3, 5, 0));
        labelCarteNord = new JLabel[3];
        for (int i = 0; i < 3; i++) {
            labelCarteNord[i] = new JLabel(iconaRetro);
            panelCarteNord.add(labelCarteNord[i]);
        }
        panelNord.add(panelCarteNord);
        areaNord.add(panelNord);

        // --- OVEST : Avversari (Carte coperte) ---
        JPanel panelOvest = creaPannelloTrasparente(new BorderLayout());
        panelOvest.setPreferredSize(new Dimension(120, 0)); // Riserva larghezza a sinistra per le carte ruotate (larghe 110 px)
        JPanel panelCarteOvest = creaPannelloTrasparente(new GridLayout(3,1,0,5));
        labelCarteOvest = new JLabel[3];
    
        for (int i = 0; i < 3; i++) {
            labelCarteOvest[i] = new JLabel(iconaRetroRuotata);
            panelCarteOvest.add(labelCarteOvest[i]);
        }
        panelOvest.add(panelCarteOvest, BorderLayout.NORTH);
        this.add(panelOvest, BorderLayout.WEST);
        
        
        // --- EST: Avversario 2 + Mazzetto Prese Avversari ---
        JPanel panelEst = creaPannelloTrasparente(new BorderLayout());
        panelEst.setPreferredSize(new Dimension(120, 0));

        JPanel panelCarteEst = creaPannelloTrasparente(new GridLayout(3, 1, 0, 5)); // 5px di gap verticale

        labelCarteEst = new JLabel[3];
        for (int i = 0; i < 3; i++) {
            labelCarteEst[i] = new JLabel(iconaRetroRuotata);
            panelCarteEst.add(labelCarteEst[i]);
        }

        panelEst.add(panelCarteEst, BorderLayout.NORTH);

        // Mazzetto Prese Avversari in basso
        labelPreseAvversari = this.creaLabelMazzettoPrese();
        panelEst.add(labelPreseAvversari, BorderLayout.SOUTH);

        this.add(panelEst, BorderLayout.EAST);
        
        // --- SUD: Carte Giocatore Umano ---
        JPanel panelSud = creaPannelloTrasparente(new FlowLayout(FlowLayout.CENTER, 20, 0)); // 20 è lo stacco da labelPreseNoi
        panelSud.setPreferredSize(new Dimension(0, 130)); // Altezza fissa per il Sud
        
        // Contenitore per le 3 carte in mano
        JPanel panelManoUmano = creaPannelloTrasparente(new GridLayout(1, 3, 5, 0));
        bottoniCarteMano = new JButton[3];
        for (int i = 0; i < 3; i++) {
            bottoniCarteMano[i] = new JButton();
            bottoniCarteMano[i].setPreferredSize(new Dimension(80, 120));
            bottoniCarteMano[i].setOpaque(false);
            bottoniCarteMano[i].setContentAreaFilled(false);
            bottoniCarteMano[i].setBorderPainted(true);
            bottoniCarteMano[i].setBorder(bordoNormale);
            bottoniCarteMano[i].setFocusPainted(false);
            panelManoUmano.add(bottoniCarteMano[i]);
        }
        panelSud.add(panelManoUmano);
        
        // Mazzetto Prese "Noi" (posizionato a fianco delle tue carte)
        labelPreseNoi = creaLabelMazzettoPrese();
        panelSud.add(labelPreseNoi);
  
        this.add(panelSud, BorderLayout.SOUTH);
        

        // --- CENTRO: Tavolo ---
        JPanel panelCentro = creaPannelloTrasparente(new BorderLayout(20,0)); // 20px di stacco tra Briscola e carte giocate
        Border bordoEsterno = BorderFactory.createEmptyBorder(30, 40, 30, 40);
        // Padding interno (15px sopra/sotto, 20px ai lati) per staccare le carte dalla linea del bordo
        Border bordoInterno = super.creaBordoSezione("Tavolo", 14, 15, 20);
        panelCentro.setBorder(BorderFactory.createCompoundBorder(bordoEsterno, bordoInterno));
        
    
        JPanel panelBriscola = creaPannelloTrasparente(new BorderLayout(0, 8));

        labelStatoGioco = new JLabel("", SwingConstants.CENTER);
        labelStatoGioco.setForeground(Color.WHITE);
        labelStatoGioco.setFont(new Font("Arial", Font.BOLD, 14));
        panelBriscola.add(labelStatoGioco, BorderLayout.NORTH);

        // Contenitore a livelli per sovrapporre il mazzo orizzontale alla briscola
        JLayeredPane layeredMazzo = new JLayeredPane();
        layeredMazzo.setPreferredSize(new Dimension(130, 110));

        // Livello inferiore: carta di briscola verticale (sporge di 20px a destra, sopra e sotto)
        labelBriscola = new JLabel();
        labelBriscola.setBounds(60, 0, 70, 110);
        layeredMazzo.add(labelBriscola, JLayeredPane.DEFAULT_LAYER);

        // Livello superiore: mazzo coperto orizzontale
        labelMazzo = new JLabel(iconaRetroRuotata);
        labelMazzo.setBounds(0, 20, 110, 70);
        layeredMazzo.add(labelMazzo, JLayeredPane.PALETTE_LAYER);

        panelBriscola.add(layeredMazzo, BorderLayout.CENTER);
        panelCentro.add(panelBriscola, BorderLayout.WEST);

        JPanel panelTavoloCarte = creaPannelloTrasparente(new GridLayout(1, 4, 10,0));
        labelCarteTavolo = new JLabel[4];
        for (int i = 0; i < 4; i++) {
            labelCarteTavolo[i] = new JLabel();
            labelCarteTavolo[i].setHorizontalAlignment(SwingConstants.CENTER); // L'immagine della carta viene posizionata esattamente al centro della propria cella, garantendo che le 4 carte sul tavolo risultino perfettamente spaziate e simmetriche tra loro.
            panelTavoloCarte.add(labelCarteTavolo[i]);
        }
        
        panelCentro.add(panelTavoloCarte, BorderLayout.CENTER);
        this.add(panelCentro, BorderLayout.CENTER);

    }
    
    /**
     * Mostra una finestra di dialogo con l'esito finale della partita.
     */
    public void mostraPopupFinePartita() {
    	
    	JOptionPane.showMessageDialog(
                this, 
                messaggioVittoria, 
                "Fine Partita", 
                JOptionPane.INFORMATION_MESSAGE
         );
    	
    	
    }

    /**
     * Aggiorna la grafica del pannello quando cambia lo stato della {@link Partita} osservata.
     */
    @Override
    public void update(Observable o, Object arg) {
        // Cast del primo parametro "o" a Partita
        if (o instanceof Partita) {
            Partita partita = (Partita) o;

         // 1. Controlla fine partita e aggiorna solo l'indicazione del seme di briscola
            if (partita.getStatoCorrente() == Stato.FINE_PARTITA) {
                Squadra vincitore = partita.getVincitoreFinale();
                if (vincitore == null) {
                    messaggioVittoria = "PARTITA FINITA IN PAREGGIO (60 - 60)!";
                } else {
                    messaggioVittoria = "PARTITA FINITA! HA VINTO LA SQUADRA: " + vincitore;
                }
                disabilitaTuttiIBottoni();
            }

            if (partita.getBriscola() != null) {
                labelStatoGioco.setText("Briscola: " + partita.getBriscola().getSeme());
            } else {
                labelStatoGioco.setText("");
            }

            // 2. Aggiorna Briscola e mazzo coperto
            Carta briscola = partita.getBriscola();
            int carteNelMazzo = (partita.getMazzo() != null) ? partita.getMazzo().getNumeroCarte() : 0;

            if (briscola != null && carteNelMazzo > 0) {
                labelBriscola.setIcon(caricaIcona(briscola.toString(), 70, 110));
                // Mostra il dorso del mazzo solo finché c'è almeno una carta sopra la briscola
                labelMazzo.setVisible(carteNelMazzo > 1);
            } else {
                labelBriscola.setIcon(null);
                labelMazzo.setVisible(false);
            }

            // 3. Mano Umano (Sud)
            List<Carta> manoUmano = partita.getManoUmano();
            for (int i = 0; i < 3; i++) {
                if (manoUmano != null && i < manoUmano.size() && manoUmano.get(i) != null) {
                    bottoniCarteMano[i].setIcon(caricaIcona(manoUmano.get(i).toString(), 80, 120)); 
                    // Nasconde la terza carta (indice 2) solo quando nascondiTerzaCarta è attivo (es. durante la pescata)
                    bottoniCarteMano[i].setVisible(!(nascondiTerzaCarta && i == 2));
                    bottoniCarteMano[i].setEnabled(partita.isTurnoUmano());
                    if (!partita.isTurnoUmano()) evidenziaCarta(i, false);
                } else {
                    bottoniCarteMano[i].setIcon(null);
                    bottoniCarteMano[i].setVisible(false);
                    evidenziaCarta(i, false);
                }
            }

            // 4. Carte coperte dei BOT (Ovest, Nord, Est)
            if (partita.getGiocatori().size() >= 4) {
                int carteOvest = partita.getGiocatori().get(1).getMano().size();
                int carteNord  = partita.getGiocatori().get(2).getMano().size();
                int carteEst   = partita.getGiocatori().get(3).getMano().size();

                for (int i = 0; i < 3; i++) {
                	// Mostra la carta del bot solo se ha almeno (i + 1) carte in mano e lo slot non va nascosto
                	boolean nascondiSlot = (nascondiTerzaCarta && i == 2);
                    labelCarteOvest[i].setVisible(i < carteOvest && !nascondiSlot);
                    labelCarteNord[i].setVisible(i < carteNord && !nascondiSlot);
                    labelCarteEst[i].setVisible(i < carteEst && !nascondiSlot);
                }
            }

            // 5. Carte sul Tavolo
            List<Carta> sulTavolo = partita.getTavolo();
            for (int i = 0; i < 4; i++) {
                if (sulTavolo != null && i < sulTavolo.size() && sulTavolo.get(i) != null) {
                    labelCarteTavolo[i].setIcon(caricaIcona(sulTavolo.get(i).toString(), 70, 110));
                } else {
                    labelCarteTavolo[i].setIcon(null);
                }
            }
            
            // 6. Aggiornamento Punteggi e Mazzetti
            List<Squadra> squadre = partita.getSquadre();
            if (squadre != null && squadre.size() >= 2) {
                aggiornaMazzettoPrese(labelPreseNoi, squadre.get(0));
                aggiornaMazzettoPrese(labelPreseAvversari, squadre.get(1));
            }
        }
        
        // Ricalcola il layout e ridisegna il pannello dopo aver aggiornato carte, punteggi e visibilità
        repaint();
        revalidate();
    }

    /**
     * Disabilita i bottoni delle carte in mano del giocatore umano.
     */
    private void disabilitaTuttiIBottoni() {
        for (int i = 0; i < bottoniCarteMano.length; i++) {
            bottoniCarteMano[i].setEnabled(false);
            evidenziaCarta(i, false);
        }
    }
    
    /**
     * Carica un'immagine dalle risorse e la ridimensiona alle dimensioni indicate.
     * 
     * @param nome nome del file senza estensione dentro {@code /images/}
     * @param larghezza larghezza desiderata in pixel
     * @param altezza altezza desiderata in pixel
     * @return l'icona ridimensionata oppure {@code null} se l'immagine non viene trovata
     */
    private ImageIcon caricaIcona(String nome, int larghezza, int altezza) {
    	String path= "/images/"+nome+".png";
        java.net.URL imgURL = getClass().getResource(path);
        if (imgURL != null) {
            ImageIcon icon = new ImageIcon(imgURL);
            Image img = icon.getImage().getScaledInstance(larghezza, altezza, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        } else {
            // controllo per vedere l'eventuale errore in console!
            System.err.println("ERRORE: Impossibile trovare l'immagine al percorso: " + path);
            return null;
        }
    }

    /**
     * Crea un'etichetta inizialmente nascosta per mostrare il mazzetto e i punti di una squadra.
     * 
     * @return l'etichetta configurata per il mazzetto delle prese
     */
    private JLabel creaLabelMazzettoPrese() {
        JLabel label = new JLabel("Punti: 0", iconaRetro, SwingConstants.CENTER);
        label.setVerticalTextPosition(SwingConstants.BOTTOM);
        label.setHorizontalTextPosition(SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setVisible(false); // Inizialmente nascosto
        return label;
    }
    
    /**
     * Aggiorna il testo dei punti e la visibilità del mazzetto delle prese di una squadra.
     * 
     * @param label etichetta del mazzetto da aggiornare
     * @param squadra squadra di riferimento da cui leggere punti e prese
     */
    private void aggiornaMazzettoPrese(JLabel label, Squadra squadra) {
        if (squadra != null && (squadra.getPuntggioSquadra() > 0 || squadra.haFattoPrese())) {
            label.setText("Punti: " + squadra.getPuntggioSquadra());
            label.setVisible(true);
        } else {
            label.setVisible(false);
        }
    }

	/**
	 * Restituisce il pulsante per tornare al menu principale.
	 * 
	 * @return il pulsante del menu
	 */
    public JButton getTornaAlMenu() {
		return tornaAlMenu;
	}
	
	/**
	 * Restituisce l'array dei bottoni delle carte in mano all'utente
	 * @return
	 */
	public JButton[] getBottoniCarteMano() {
		return bottoniCarteMano;
	}
	
	/**
	 * Imposta se nascondere temporaneamente il terzo slot carta durante una pescata.
	 * 
	 * @param nascondi {@code true} per nascondere la terza carta, {@code false} altrimenti
	 */
	public void setNascondiTerzaCarta(boolean nascondi) {
	    this.nascondiTerzaCarta = nascondi;
	}
	
	/**
	 * Rende visibile la terza carta del giocatore indicato al termine della sua pescata.
	 * 
	 * @param idGiocatore indice del giocatore (0..3)
	 */
	private void scopriTerzaCartaGiocatore(int idGiocatore) {
	    switch (idGiocatore) {
	        case 0:
	            if (bottoniCarteMano[2].getIcon() != null) {
	                bottoniCarteMano[2].setVisible(true);
	            }
	            break;
	        case 1:
	            labelCarteOvest[2].setVisible(true);
	            break;
	        case 2:
	            labelCarteNord[2].setVisible(true);
	            break;
	        case 3:
	            labelCarteEst[2].setVisible(true);
	            break;
	    }
	}
	
	//
	// GESTIONE ANIMAZIONI GRAFICHE
	// 
	
	/**
	 * Crea una {@link JLabel} temporanea posizionata sul {@code GlassPane}
	 * per rappresentare una carta in movimento.
	 */
	private JLabel creaCartaVolante(ImageIcon icona, Point posizione, JPanel glassPane) {
	    JLabel carta = new JLabel(icona);
	    carta.setBounds(posizione.x, posizione.y, 70, 110);
	    glassPane.add(carta);
	    return carta;
	}

	/**
	 * Interrompe immediatamente eventuali animazioni attive e ripristina lo stato
	 * di visibilità delle carte in mano.
	 */
	public void fermaAnimazioni() {
	    nascondiTerzaCarta = false;
	    gestoreAnimazioni.fermaTutto();
	}
	
	/**
	 * Evidenzia o ripristina graficamente una carta nella mano del giocatore umano,
	 * applicando un bordo dorato e il cursore a manina quando il bottone è abilitato.
	 * 
	 * @param indice indice della carta in mano ({@code 0..2})
	 * @param attiva {@code true} per attivare l'evidenziazione, {@code false} per ripristinare l'aspetto normale
	 */
	public void evidenziaCarta(int indice, boolean attiva) {
	    if (indice < 0 || indice >= bottoniCarteMano.length) return;
	    JButton btn = bottoniCarteMano[indice];
	    if (attiva && btn.isEnabled()) {
	        btn.setBorder(bordoSpeciale);
	        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
	    } else {
	        btn.setBorder(bordoNormale);
	        btn.setCursor(Cursor.getDefaultCursor());
	    }
	}

	/**
	 * Anima il lancio di una singola carta dalla mano di un giocatore (umano o IA)
	 * verso lo slot assegnato al centro del tavolo.
	 *
	 * @param idGiocatore       indice del giocatore che effettua la giocata ({@code 0}=Sud, {@code 1}=Ovest, {@code 2}=Nord, {@code 3}=Est)
	 * @param indiceCartaInMano posizione della carta nella mano del giocatore ({@code 0..2})
	 * @param nomeCarta         identificativo grafico della carta (es. {@code "1_Bastoni"})
	 * @param slotTavolo        indice dello slot di destinazione sul tavolo centrale ({@code 0..3})
	 * @param alTermine         callback eseguita al termine del volo per aggiornare il Model
	 */
	public void animaGiocata(int idGiocatore, int indiceCartaInMano, String nomeCarta, int slotTavolo, Runnable alTermine) {
	    JComponent origine = null;
	    if (idGiocatore == 0) origine = bottoniCarteMano[indiceCartaInMano];
	    else if (idGiocatore == 1) origine = labelCarteOvest[indiceCartaInMano];
	    else if (idGiocatore == 2) origine = labelCarteNord[indiceCartaInMano];
	    else if (idGiocatore == 3) origine = labelCarteEst[indiceCartaInMano];

	    JComponent destinazione = labelCarteTavolo[slotTavolo];
	    if (origine == null || destinazione == null) {
	        if (alTermine != null) alTermine.run();
	        return;
	    }

	    JPanel glassPane = gestoreAnimazioni.preparaGlassPane(alTermine);
	    if (glassPane == null) return;

	    // Converte le coordinate locali dei pannelli contenitori nel sistema di riferimento del GlassPane
	    Point puntoInizio = gestoreAnimazioni.calcolaPosizione(origine, glassPane);
	    Point puntoFine = gestoreAnimazioni.calcolaPosizione(destinazione, glassPane);

	    // Nasconde subito la carta nella mano per evitare duplicazioni visive durante il tragitto
	    origine.setVisible(false);

	    // Crea la label temporanea della carta in volo sul GlassPane
	    JLabel labelAnimata = creaCartaVolante(caricaIcona(nomeCarta, 70, 110), puntoInizio, glassPane);

	    // Interpola lo spostamento in 12 fotogrammi da 15 ms (~180 ms complessivi)
	    int passiTotali = 12;
	    gestoreAnimazioni.avviaTimer(15, new ActionListener() {
	        private int passo = 0;

	        @Override
	        public void actionPerformed(ActionEvent e) {
	            passo++;
	            gestoreAnimazioni.muovi(labelAnimata, puntoInizio, puntoFine, (double) passo / passiTotali);
	            glassPane.repaint();

	            if (passo >= passiTotali) {
	                gestoreAnimazioni.chiudi(glassPane, alTermine);
	            }
	        }
	    });
	}

	/**
	 * Anima la pescata sequenziale di 4 carte dal mazzo (o dalla briscola scoperta
	 * all'ultima pescata) verso ciascun giocatore, rispettando l'ordine di presa
	 * a partire dal vincitore della mano.
	 *
	 * @param idVincitore indice del giocatore che ha vinto l'ultima mano e pesca per primo ({@code 0..3})
	 * @param alTermine   callback eseguita quando tutti e 4 i giocatori hanno ricevuto la nuova carta
	 */
	public void animaPescata(int idVincitore, Runnable alTermine) {
	    JPanel glassPane = gestoreAnimazioni.preparaGlassPane(alTermine);
	    if (glassPane == null) return;

	    JComponent origine = labelMazzo.isVisible() ? labelMazzo : labelBriscola;
	    Point pInizio = gestoreAnimazioni.calcolaPosizione(origine, glassPane);

	    JLabel cartaVolante = creaCartaVolante(iconaRetro, pInizio, glassPane);

	    // Numero di scatti del timer necessari affinché una singola carta completi il tragitto
	    int passiPerCarta = 25;
	    
	    // Avvia un timer con intervallo di 15 ms (circa 375 ms per carta: 25 * 15 ms)
	    gestoreAnimazioni.avviaTimer(15, new ActionListener() {
	    	// Contatore globale dei fotogrammi dall'inizio dell'intera sequenza (4 carte = 100 passi)   
	    	private int passo = 0;

	        @Override
	        public void actionPerformed(ActionEvent e) {
	            passo++;
	            // Indice della carta attualmente in volo (0..3): la divisione intera cambia valore ogni 25 passi
	            int cartaCorrente = (passo - 1) / passiPerCarta;
	            // Fotogramma relativo alla carta corrente (1..25): il modulo fa ripartire il conteggio a ogni carta
	            int subPasso = ((passo - 1) % passiPerCarta) + 1;
	            // Indice del giocatore destinatario (0..3), partendo dal vincitore della mano e ruotando sul tavolo
	            int idDest = (idVincitore + cartaCorrente) % 4;

	            // Individua lo slot di riferimento del giocatore destinatario
	            JComponent dest = null;
	            if (idDest == 0) dest = bottoniCarteMano[2];
	            else if (idDest == 1) dest = labelCarteOvest[2];
	            else if (idDest == 2) dest = labelCarteNord[2];
	            else if (idDest == 3) dest = labelCarteEst[2];

	            // 
	            Point pFine = gestoreAnimazioni.calcolaPosizione(dest, glassPane);

	            gestoreAnimazioni.muovi(cartaVolante, pInizio, pFine, (double) subPasso / passiPerCarta);
	            glassPane.repaint();

	            if (subPasso == passiPerCarta) {
	                scopriTerzaCartaGiocatore(idDest);
	            }

	            if (passo >= passiPerCarta * 4) {
	                gestoreAnimazioni.chiudi(glassPane, () -> {
	                    nascondiTerzaCarta = false;
	                    if (alTermine != null) alTermine.run();
	                });
	            }
	        }
	    });
	}

	/**
	 * Anima la distribuzione iniziale delle 12 carte (3 per giocatore, distribuite una a giro)
	 * all'avvio di una nuova partita, scoprendo al termine la carta di briscola e la relativa
	 * indicazione testuale.
	 *
	 * @param alTermine callback eseguita al termine della distribuzione per avviare il primo turno
	 */
	public void animaDistribuzione(Runnable alTermine) {
	    JPanel glassPane = gestoreAnimazioni.preparaGlassPane(alTermine);
	    if (glassPane == null) return;

	    // Forza il calcolo immediato dei layout affinché le coordinate dei 12 slot siano aggiornate
	    SwingUtilities.getRootPane(this).validate();

	    Point pInizio = gestoreAnimazioni.calcolaPosizione(labelMazzo, glassPane);

	    // Matrice [giocatore][indiceCarta] per indirizzare facilmente i 12 slot
	    JComponent[][] mani = {
	        bottoniCarteMano,
	        labelCarteOvest,
	        labelCarteNord,
	        labelCarteEst
	    };

	    // 1. Pre-calcola le 12 coordinate di arrivo in ordine di distribuzione (giro 1, giro 2, giro 3)
	    Point[] puntiFine = new Point[12];
	    for (int i = 0; i < 12; i++) {
	    		puntiFine[i] = gestoreAnimazioni.calcolaPosizione(mani[i % 4][i / 4], glassPane);
	    }

	    // 2. Nasconde carte, briscola e scritta prima di avviare il lancio dal mazzo
	    labelBriscola.setVisible(false);
	    labelStatoGioco.setForeground(new Color(0, 0, 0, 0));
	    for (int i = 0; i < 3; i++) {
	        bottoniCarteMano[i].setVisible(false);
	        bottoniCarteMano[i].setEnabled(false);
	        labelCarteOvest[i].setVisible(false);
	        labelCarteNord[i].setVisible(false);
	        labelCarteEst[i].setVisible(false);
	    }

	    // 3. Lancia le 12 carte in sequenza rapida (8 fotogrammi da 15 ms per carta)
	    JLabel cartaVolante = creaCartaVolante(iconaRetro, pInizio, glassPane);

	    int passiPerCarta = 8;
	    gestoreAnimazioni.avviaTimer(15, new ActionListener() {
	        private int passo = 0;

	        @Override
	        public void actionPerformed(ActionEvent e) {
	            passo++;
	            int cartaCorrente = (passo - 1) / passiPerCarta;
	            int subPasso = ((passo - 1) % passiPerCarta) + 1;

	            // Riproduce il suono di distribuzione all'inizio del volo di ogni carta (sul 1° degli 8 passi previsti per ciascuna)
	            if (subPasso == 1) {
	                AudioManager.getInstance().play("/audio/placeCard.wav");
	            }

	            gestoreAnimazioni.muovi(cartaVolante, pInizio, puntiFine[cartaCorrente], (double) subPasso / passiPerCarta);
	            glassPane.repaint();

	            // Appena la carta raggiunge lo slot, la rende visibile nella mano del giocatore
	            if (subPasso == passiPerCarta) {
	                mani[cartaCorrente % 4][cartaCorrente / 4].setVisible(true);
	            }

	            // Completata la 12a carta, scopre la briscola, riabilita i bottoni e avvia la partita
	            if (passo >= passiPerCarta * 12) {
	                AudioManager.getInstance().play("/audio/placeCard.wav");
	                labelBriscola.setVisible(true);
	                labelStatoGioco.setForeground(Color.WHITE);
	                for (JButton b : bottoniCarteMano) {
	                    b.setEnabled(true);
	                }
	                gestoreAnimazioni.chiudi(glassPane, alTermine);
	            }
	        }
	    });
	    
	}

	/**
	 * Anima la raccolta simultanea delle 4 carte presenti sul tavolo centrale,
	 * facendole convergere in parallelo verso il mazzetto delle prese della squadra vincitrice.
	 *
	 * @param idVincitore indice del giocatore che ha vinto la mano ({@code 0} o {@code 2} per Noi, {@code 1} o {@code 3} per Avversari)
	 * @param alTermine   callback eseguita a raccolta completata per aggiornare punteggi e mazzetti
	 */
	public void animaManoVinta(int idVincitore, Runnable alTermine) {
	    JPanel glassPane = gestoreAnimazioni.preparaGlassPane(alTermine);
	    if (glassPane == null) return;

	    JComponent destinazione = (idVincitore == 0 || idVincitore == 2) ? labelPreseNoi : labelPreseAvversari;

	    // Alla prima presa della squadra, il mazzetto delle prese è ancora invisibile e Swing
	    // gli assegna coordinate (0, 0). Lo si rende temporaneamente visibile forzando validate()
	    // sul contenitore per leggerne la posizione reale, quindi lo nascondiamo subito.
	    boolean eraNascosta = !destinazione.isVisible();
	    if (eraNascosta) {
	        destinazione.setVisible(true);
	        destinazione.getParent().validate();
	    }
	    Point puntoFine = gestoreAnimazioni.calcolaPosizione(destinazione, glassPane);
	    if (eraNascosta) {
	        destinazione.setVisible(false);
	    }

	    Point[] puntiInizio = new Point[4];
	    JLabel[] carteVolanti = new JLabel[4];

	    // Crea 4 JLabel indipendenti sul GlassPane corrispondenti alle 4 carte sul tavolo
	    for (int i = 0; i < 4; i++) {
	        puntiInizio[i] = gestoreAnimazioni.calcolaPosizione(labelCarteTavolo[i], glassPane);
	        //Calcola quanto spazio vuoto c'è in orizzontale tra la larghezza della JLabel e la larghezza della carta (70 px), poi divide per 2 per spostare il punto di partenza al bordo sinistro dell'immagine centrata.
	        //(la label ha dimensioni maggiori della carta 70x110 e l'icona è centrata)
	        puntiInizio[i].x += (labelCarteTavolo[i].getWidth() - 70) / 2;
	        //stesso discorso di cui sopra ma in verticale
	        puntiInizio[i].y += (labelCarteTavolo[i].getHeight() - 110) / 2;

	        carteVolanti[i] = creaCartaVolante((ImageIcon) labelCarteTavolo[i].getIcon(), puntiInizio[i], glassPane);
	        labelCarteTavolo[i].setIcon(null);
	    }

	    // Muove tutte e 4 le carte simultaneamente in 18 fotogrammi da 15 ms (~270 ms)
	    int passiTotali = 18;
	    gestoreAnimazioni.avviaTimer(15, new ActionListener() {
	        private int passo = 0;

	        @Override
	        public void actionPerformed(ActionEvent e) {
	            passo++;
	            double progresso = (double) passo / passiTotali;
	            for (int i = 0; i < 4; i++) {
	                gestoreAnimazioni.muovi(carteVolanti[i], puntiInizio[i], puntoFine, progresso);
	            }
	            glassPane.repaint();

	            if (passo >= passiTotali) {
	                gestoreAnimazioni.chiudi(glassPane, alTermine);
	            }
	        }
	    });
	}

}
	
	

