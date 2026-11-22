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
    private Timer timerAnimazione;
    

    // Immagine standard per il retro delle carte giocate coperte
    private final ImageIcon iconaRetro = caricaIcona("retro", 70, 110);
    private final ImageIcon iconaRetroRuotata= caricaIcona("retro_ruotata", 110,70);

    public PannelloGioco() {
       
        setLayout(new BorderLayout());
        
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        inizializzaInterfaccia();
        
    }

    private void inizializzaInterfaccia() {
        // --- NORD CONTENITORE ---
        JPanel areaNord = creaPannelloTrasparente(new GridLayout(2, 1));
        this.add(areaNord, BorderLayout.NORTH);
        
        // Menu Nord
        JPanel panelMenuNord = creaPannelloTrasparente(new FlowLayout(FlowLayout.RIGHT));
        tornaAlMenu = creaBottoneStilizzato("MENU");
        panelMenuNord.add(tornaAlMenu);
        areaNord.add(panelMenuNord);
        
        // Nord: Compagno (Carte coperte)
        JPanel panelNord = creaPannelloTrasparente(new FlowLayout());
        panelNord.setPreferredSize(new Dimension(0, 120)); // Altezza fissa per il Nord
        labelCarteNord = new JLabel[3];
        for (int i = 0; i < 3; i++) {
            labelCarteNord[i] = new JLabel(iconaRetro);
            panelNord.add(labelCarteNord[i]);
        }
        areaNord.add(panelNord);

        // --- OVEST : Avversari (Carte coperte) ---
        JPanel panelOvest = creaPannelloTrasparente(new BorderLayout());
        panelOvest.setPreferredSize(new Dimension(120, 0)); // Larghezza fissa per gli avversari Ovest ed Est (80px per contenere le carte da 70px)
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

        // Contenitore centrale per le carte Ovest/Est che centra il GridLayout
        JPanel panelCarteEstWrapper = creaPannelloTrasparente(new GridBagLayout());
        JPanel panelCarteEst = creaPannelloTrasparente(new GridLayout(3, 1, 0, 5)); // 5px di gap verticale

        labelCarteEst = new JLabel[3];
        for (int i = 0; i < 3; i++) {
            labelCarteEst[i] = new JLabel(iconaRetroRuotata);
            panelCarteEst.add(labelCarteEst[i]);
        }
        panelCarteEstWrapper.add(panelCarteEst);

        panelEst.add(panelCarteEstWrapper, BorderLayout.NORTH);

        // Mazzetto Prese Avversari in basso
        labelPreseAvversari = this.creaLabelMazzettoPrese();
        panelEst.add(labelPreseAvversari, BorderLayout.SOUTH);

        this.add(panelEst, BorderLayout.EAST);
        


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

        // --- SUD: Carte Giocatore Umano ---
        JPanel panelSud = creaPannelloTrasparente(new FlowLayout(FlowLayout.CENTER, 20, 0));
        panelSud.setPreferredSize(new Dimension(0, 130)); // Altezza fissa per il Sud
        
        // Contenitore per le 3 carte in mano
        JPanel panelManoUmano = creaPannelloTrasparente(new FlowLayout());
        bottoniCarteMano = new JButton[3];
        for (int i = 0; i < 3; i++) {
            bottoniCarteMano[i] = new JButton();
            bottoniCarteMano[i].setPreferredSize(new Dimension(80, 120));
            bottoniCarteMano[i].setOpaque(false);
            bottoniCarteMano[i].setContentAreaFilled(false);
            bottoniCarteMano[i].setBorderPainted(false);
            bottoniCarteMano[i].setFocusPainted(false);
            panelManoUmano.add(bottoniCarteMano[i]);
        }
        panelSud.add(panelManoUmano);
        
        // Mazzetto Prese "Noi" (posizionato a fianco delle tue carte)
        labelPreseNoi = creaLabelMazzettoPrese();
        panelSud.add(labelPreseNoi);
  
        this.add(panelSud, BorderLayout.SOUTH);
    }
    
    public void mostraPopupFinePartita() {
    	
    	JOptionPane.showMessageDialog(
                this, 
                messaggioVittoria, 
                "Fine Partita", 
                JOptionPane.INFORMATION_MESSAGE
         );
    	
    	
    }

    // =========================================================================
    // OBSERVER UPDATE: Riceve gli oggetti Carta dal Model e imposta le icone
    // =========================================================================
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
                    bottoniCarteMano[i].setVisible(!(nascondiTerzaCarta && i == 2));
                    bottoniCarteMano[i].setEnabled(partita.isTurnoUmano());
                } else {
                    bottoniCarteMano[i].setIcon(null);
                    bottoniCarteMano[i].setVisible(false);
                }
            }

            // 4. Carte coperte dei BOT (Ovest, Nord, Est)
            if (partita.getGiocatori().size() >= 4) {
                int carteOvest = partita.getGiocatori().get(1).getMano().size();
                int carteNord  = partita.getGiocatori().get(2).getMano().size();
                int carteEst   = partita.getGiocatori().get(3).getMano().size();

                for (int i = 0; i < 3; i++) {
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

        repaint();
        revalidate();
    }

    private void disabilitaTuttiIBottoni() {
        for (JButton b : bottoniCarteMano) {
            b.setEnabled(false);
        }
    }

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

    
    private JPanel creaPannelloTrasparente(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false); 
        return panel;
    }
    
    private JLabel creaLabelMazzettoPrese() {
        JLabel label = new JLabel("Punti: 0", iconaRetro, SwingConstants.CENTER);
        label.setVerticalTextPosition(SwingConstants.BOTTOM);
        label.setHorizontalTextPosition(SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setVisible(false); // Inizialmente nascosto
        return label;
    }
    

    private void aggiornaMazzettoPrese(JLabel label, Squadra squadra) {
        if (squadra != null && (squadra.getPuntggioSquadra() > 0 || squadra.haFattoPrese())) {
            label.setText("Punti: " + squadra.getPuntggioSquadra());
            label.setVisible(true);
        } else {
            label.setVisible(false);
        }
    }

	public JButton getTornaAlMenu() {
		return tornaAlMenu;
	}
	
	
	public JButton[] getBottoniCarteMano() {
		return bottoniCarteMano;
	}
	
	public void setNascondiTerzaCarta(boolean nascondi) {
	    this.nascondiTerzaCarta = nascondi;
	}
	
	private JPanel preparaGlassPane(Runnable alTermine) {
	    JRootPane rootPane = SwingUtilities.getRootPane(this);
	    if (rootPane == null) {
	        if (alTermine != null) alTermine.run();
	        return null;
	    }

	    JPanel glassPane = (JPanel) rootPane.getGlassPane();
	    glassPane.setLayout(null);
	    glassPane.setOpaque(false);
	    glassPane.setVisible(true);
	    return glassPane;
	}
	
	private void chiudiGlassPane(JPanel glassPane, Timer timer, Runnable alTermine) {
	    if (timer != null) {
	        timer.stop();
	    }
	    
	    if (timer == timerAnimazione) {
	        timerAnimazione = null;
	    }
	    
	    if (glassPane != null) {
	        glassPane.removeAll();
	        glassPane.setVisible(false);
	        glassPane.repaint();
	    }
	    if (alTermine != null) {
	        alTermine.run();
	    }
	}

	public void fermaAnimazioni() {
		nascondiTerzaCarta = false;
	    if (timerAnimazione != null) {
	        timerAnimazione.stop();
	        timerAnimazione = null;
	    }
	    JRootPane rootPane = SwingUtilities.getRootPane(this);
	    if (rootPane != null) {
	        JPanel glassPane = (JPanel) rootPane.getGlassPane();
	        glassPane.removeAll();
	        glassPane.setVisible(false);
	        glassPane.repaint();
	    }
	}
	
	// ANIMAZIONE GLASSPANE 
	public void animaGiocata(int idGiocatore, int indiceCartaInMano, String nomeCarta, int slotTavolo, Runnable alTermine) {
	    // 1. Individua i componenti di partenza e arrivo in base alle informazioni di gioco
	    JComponent origine = null;
	    if (idGiocatore == 0) { // Umano
	        origine = bottoniCarteMano[indiceCartaInMano];
	    } else if (idGiocatore == 1) { // Ovest
	        origine = labelCarteOvest[indiceCartaInMano];
	    } else if (idGiocatore == 2) { // Nord
	        origine = labelCarteNord[indiceCartaInMano];
	    } else if (idGiocatore == 3) { // Est
	        origine = labelCarteEst[indiceCartaInMano];
	    }

	    JComponent destinazione = labelCarteTavolo[slotTavolo];
	    
	    
	    // controllo di sicurezza 1 per evitare NullPointer Exception
	    if (origine == null || destinazione == null) {
	        if (alTermine != null) alTermine.run();
	        return;
	    }

	    // 2. Prepara il GlassPane
	    JPanel glassPane = preparaGlassPane(alTermine);
	    if (glassPane == null) return;
	       
	    
	    // 3. Calcola posizioni e crea l'icona
	    Point puntoInizio = SwingUtilities.convertPoint(origine.getParent(), origine.getLocation(), glassPane);
	    Point puntoFine = SwingUtilities.convertPoint(destinazione.getParent(), destinazione.getLocation(), glassPane);
	    
	 // Nasconde subito la carta dalla mano mentre parte quella volante
	    origine.setVisible(false);
	    
	    ImageIcon iconaCarta = caricaIcona(nomeCarta, 70, 110);
	    JLabel labelAnimata = new JLabel(iconaCarta);
	    labelAnimata.setBounds(puntoInizio.x, puntoInizio.y, 70, 110);
	    glassPane.add(labelAnimata);

	    // 4. Esegui l'animazione con il Timer
	    int passiTotali = 12;
	    Timer timer = new Timer(15, null);
	    timer.addActionListener(new ActionListener() { // classe anonima
	        private int passo = 0;

	        @Override
	        public void actionPerformed(ActionEvent e) {
	            passo++;
	            double progresso = (double) passo / passiTotali;

	            int x = (int) (puntoInizio.x + progresso * (puntoFine.x - puntoInizio.x));
	            int y = (int) (puntoInizio.y + progresso * (puntoFine.y - puntoInizio.y));

	            labelAnimata.setLocation(x, y);
	            glassPane.repaint();

	            if (passo >= passiTotali) {
	                chiudiGlassPane(glassPane, (Timer) e.getSource(), alTermine);
	            }
	        }
	    });
	    
	    timerAnimazione=timer;
	    timer.start();
	}
	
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
	
	public void animaPescata(int idVincitore, Runnable alTermine) {
	   
	    JComponent origine = labelMazzo.isVisible() ? labelMazzo : labelBriscola;

	    JComponent[] destinazioni = {
	        bottoniCarteMano[1], // 0: Sud (Umano)
	        labelCarteOvest[2],  // 1: Ovest
	        labelCarteNord[1],   // 2: Nord
	        labelCarteEst[2]     // 3: Est
	    };

	    JPanel glassPane = preparaGlassPane(alTermine);
	    if (glassPane == null) return;
	    	

	    Point pInizio = SwingUtilities.convertPoint(origine.getParent(), origine.getLocation(), glassPane);
	    JLabel cartaVolante = new JLabel(iconaRetro);
	    cartaVolante.setBounds(pInizio.x, pInizio.y, 70, 110);
	    glassPane.add(cartaVolante);

	    int passiPerCarta = 25;
	    Timer timer = new Timer(15, null);
	    timer.addActionListener(new ActionListener() {
	        private int passo = 0;

	        @Override
	        public void actionPerformed(ActionEvent e) {
	            passo++;
	            int cartaCorrente = (passo - 1) / passiPerCarta;     // Vale 0, 1, 2 o 3
	            int subPasso = ((passo - 1) % passiPerCarta) + 1;    // Vale da 1 a passiPerCarta
	            int idGiocatoreDest = (idVincitore + cartaCorrente) % 4;

	            JComponent dest = destinazioni[idGiocatoreDest];
	            Point pFine = SwingUtilities.convertPoint(dest.getParent(), dest.getLocation(), glassPane);

	            // Per Sud (0) e Nord (2), compensa la centratura del FlowLayout puntando al 3° slot a destra
	            if (idGiocatoreDest == 0 || idGiocatoreDest == 2) {
	                pFine.x += dest.getWidth() / 2;
	            }

	            double progresso = (double) subPasso / passiPerCarta;
	            int x = (int) (pInizio.x + progresso * (pFine.x - pInizio.x));
	            int y = (int) (pInizio.y + progresso * (pFine.y - pInizio.y));

	            cartaVolante.setLocation(x, y);
	            glassPane.repaint();

	            // Appena la singola carta arriva a destinazione, scopre la 3ª carta solo di quel giocatore
	            if (subPasso == passiPerCarta) {
	                scopriTerzaCartaGiocatore(idGiocatoreDest);
	            }

	            // Finite tutte e 4 le carte, pulisce e chiude l'animazione
	            if (passo >= passiPerCarta * 4) {
	                nascondiTerzaCarta = false;
	                chiudiGlassPane(glassPane, (Timer) e.getSource(), alTermine);
	            }
	        }
	    });
	    timerAnimazione= timer;
	    timer.start();
	}
	

	public void animaManoVinta(int idVincitore, Runnable alTermine) {
	    JPanel glassPane = preparaGlassPane(alTermine);
	    if (glassPane == null) return;

	    // 1. Individua il mazzetto di destinazione (Noi = 0 o 2, Avversari = 1 o 3)
	    JComponent destinazione = (idVincitore == 0 || idVincitore == 2) ? labelPreseNoi : labelPreseAvversari;

	    // Se è la prima presa della squadra, rende temporaneamente visibile il mazzetto
	    // per far calcolare al layout le coordinate reali ed evitare che voli a (0,0)
	    boolean eraNascosta = !destinazione.isVisible();
	    if (eraNascosta) {
	        destinazione.setVisible(true);
	        destinazione.getParent().validate(); 
	        // Senza validate(), la riga subito dopo (destinazione.getLocation()) leggerebbe ancora le vecchie coordinate (0, 0) 
	        //prima che Swing abbia avuto il tempo di calcolare quelle vere. Chiamando validate() forziamo quel calcolo in modo sincrono e immediato, ottenendo subito il punto di arrivo reale delle carte.
	    }
	    Point puntoFine = SwingUtilities.convertPoint(destinazione.getParent(), destinazione.getLocation(), glassPane);
	    if (eraNascosta) {
	        destinazione.setVisible(false);
	    }

	    // 2. Preleva le 4 carte dal tavolo e le sposta sul GlassPane
	    Point[] puntiInizio = new Point[4];
	    JLabel[] carteVolanti = new JLabel[4];

	    for (int i = 0; i < 4; i++) {
	        puntiInizio[i] = SwingUtilities.convertPoint(
	            labelCarteTavolo[i].getParent(),
	            labelCarteTavolo[i].getLocation(),
	            glassPane
	        );
	        // Centra l'immagine 70x110 rispetto alla cella del tavolo
	        puntiInizio[i].x += (labelCarteTavolo[i].getWidth() - 70) / 2;
	        puntiInizio[i].y += (labelCarteTavolo[i].getHeight() - 110) / 2;

	        carteVolanti[i] = new JLabel(labelCarteTavolo[i].getIcon());
	        carteVolanti[i].setBounds(puntiInizio[i].x, puntiInizio[i].y, 70, 110);
	        glassPane.add(carteVolanti[i]);

	        // Svuota subito lo slot sul tavolo
	        labelCarteTavolo[i].setIcon(null);
	    }

	    // 3. Muove tutte e 4 le carte contemporaneamente verso il mazzetto
	    int passiTotali = 18;
	    Timer timer = new Timer(15, null);
	    timer.addActionListener(new ActionListener() {
	        private int passo = 0;

	        @Override
	        public void actionPerformed(ActionEvent e) {
	            passo++;
	            double progresso = (double) passo / passiTotali;

	            for (int i = 0; i < 4; i++) {
	                int x = (int) (puntiInizio[i].x + progresso * (puntoFine.x - puntiInizio[i].x));
	                int y = (int) (puntiInizio[i].y + progresso * (puntoFine.y - puntiInizio[i].y));
	                carteVolanti[i].setLocation(x, y);
	            }
	            glassPane.repaint();

	            if (passo >= passiTotali) {
	                chiudiGlassPane(glassPane, (Timer) e.getSource(), alTermine);
	            }
	        }
	    });
	    timerAnimazione=timer;
	    timer.start();
	}
	
	public void animaDistribuzione(Runnable alTermine) {
	    // Nasconde temporaneamente le 12 carte e la briscola (il mazzo resta visibile)
	    labelBriscola.setVisible(false);
	    labelStatoGioco.setForeground(new Color(0, 0, 0, 0)); // trasparente per mantenere lo spazio nel layout
	    
	    for (int i = 0; i < 3; i++) {
	        bottoniCarteMano[i].setVisible(false);
	        bottoniCarteMano[i].setEnabled(false);
	        labelCarteOvest[i].setVisible(false);
	        labelCarteNord[i].setVisible(false);
	        labelCarteEst[i].setVisible(false);
	    }

	    Timer timer = new Timer(110, null);
	    timer.addActionListener(new ActionListener() {
	        private int passo = 0;

	        @Override
	        public void actionPerformed(ActionEvent e) {
	            AudioManager.getInstance().play("/audio/placeCard.wav");

	            if (passo < 12) {
	                // Passi 0..11: distribuisce le 12 carte a giro
	                int giocatore = passo % 4; // 0=Sud, 1=Ovest, 2=Nord, 3=Est
	                int carta = passo / 4;     // 0, 1, 2

	                if (giocatore == 0) bottoniCarteMano[carta].setVisible(true);
	                else if (giocatore == 1) labelCarteOvest[carta].setVisible(true);
	                else if (giocatore == 2) labelCarteNord[carta].setVisible(true);
	                else labelCarteEst[carta].setVisible(true);
	                passo++;
	            } else {
	                // Passo 12: scopre la briscola sotto il mazzo e avvia il turno
	                labelBriscola.setVisible(true);
	                labelStatoGioco.setForeground(Color.WHITE);
	                
	                ((Timer) e.getSource()).stop();
	                timerAnimazione = null;
	                for (JButton b : bottoniCarteMano) b.setEnabled(true);
	                if (alTermine != null) alTermine.run();
	            }
	        }
	    });

	    timerAnimazione = timer;
	    timer.start();
	}
		

	
    
    
}


