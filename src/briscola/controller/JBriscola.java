package briscola.controller;


import java.awt.event.ActionListener;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import briscola.model.*;
import briscola.view.AudioManager;
import briscola.view.FinestraGiocoJBriscola;
import briscola.view.Pannello;
import briscola.view.PannelloProfilo;

@SuppressWarnings("deprecation")
public class JBriscola {

    private Partita model;
    private FinestraGiocoJBriscola view;
    
    private Timer timerPulizia;
    private Timer timerBot;

    public JBriscola(Partita model, FinestraGiocoJBriscola view) {
        this.model = model;
        this.view = view;
        
     // Registrazione Observer
        this.model.addObserver(view.getPannelloGioco());
        this.model.addObserver(view.getPannelloMenu());
        this.model.addObserver(view.getPannelloProfilo());
        
     // CARICAMENTO INIZIALE PROFILO
        caricaOInizializzaProfilo();

     // --- 1. AZIONI MENU ---
        view.getPannelloMenu().getGioca().addActionListener(e->{
        	
        	if(this.model.getGiocatori().isEmpty()) {
        		String nick= this.model.getProfilo().getNickname();
        		this.model.preparaPartitaASquadre(new GiocatoreUmano(nick)); // Attenzione da completare!!!
        	}
        	
        	this.model.inizializzaPartita();
        	view.mostraSchermata(Pannello.TipoPannello.GIOCO.name());
        	
        	view.getPannelloGioco().animaDistribuzione(() -> gestisciAvanzamentoTurno());
        	
        });
        
     
        view.getPannelloMenu().getProfilo().addActionListener(e->{
        	
        	// Ricarica il profilo dal model per annullare eventuali modifiche non salvate
            view.getPannelloProfilo().caricaDatiProfilo(this.model.getProfilo());
        	
        	view.mostraSchermata(Pannello.TipoPannello.PROFILO.name());
        	
        });
        
        
     // --- 2. AZIONI PANNELLO PROFILO ---
        PannelloProfilo pannelloProfilo = view.getPannelloProfilo();

        // SALVA MODIFICHE
        pannelloProfilo.getBtnSalva().addActionListener(e -> {
            String nuovoNick = pannelloProfilo.getNicknameInserito();
            if (nuovoNick.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Inserisci un nickname valido!", "Attenzione", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Profilo p = this.model.getProfilo();
            p.setNickname(nuovoNick);
            p.setAvatarPath(pannelloProfilo.getAvatarSelezionato());

            GestoreProfilo.salva(p);
            this.model.setProfilo(p); // Notifica la View per sicurezza
            
         // BLOCCHIAMO I CAMPI DOPO IL SALVATAGGIO
            pannelloProfilo.impostaCampiModificabili(false);

            JOptionPane.showMessageDialog(view, "Profilo aggiornato!");
        });
        
        // RESETTA PROFILO
        pannelloProfilo.getBtnReset().addActionListener(e -> {
            int conferma = JOptionPane.showConfirmDialog(
                view, 
                "Sei sicuro di voler resettare il profilo e tutte le statistiche?", 
                "Conferma Reset", 
                JOptionPane.YES_NO_OPTION, 
                JOptionPane.WARNING_MESSAGE
            );

            if (conferma == JOptionPane.YES_OPTION) {
                Profilo nuovoProfilo = new Profilo("Giocatore");
                this.model.setProfilo(nuovoProfilo);
                GestoreProfilo.salva(nuovoProfilo);
                
             // SBLOCCHIAMO I CAMPI PER PERMETTERE L'INSERIMENTO DI NUOVI DATI
                pannelloProfilo.impostaCampiModificabili(true);
                
                JOptionPane.showMessageDialog(view, "Profilo resettato con successo!");
            }
        });

        // TORNA AL MENU
        pannelloProfilo.getBtnTornaMenu().addActionListener(e -> {
            view.mostraSchermata(Pannello.TipoPannello.MENU.name());
        });

        
        // --- 3. AZIONI PANNELLO GIOCO ---  
        view.getPannelloGioco().getTornaAlMenu().addActionListener(e -> {
        	
        	// Mostra l'allert di conferma uscita
        	int scelta= JOptionPane.showConfirmDialog(
        			view.getPannelloGioco(), 
        			"Attenzione: tornando al menu la partita attuale verrà resettata!\nSei sicuro di voler uscire?",
        	        "Conferma Uscita",
        	        JOptionPane.YES_NO_OPTION,
        	        JOptionPane.WARNING_MESSAGE
        			);
        	// Se si pricedi al reset e torna al menu
        	if(scelta==JOptionPane.YES_NO_OPTION) {
        		
        		// Ferma eventuali timer e animazioni in corso!
        		    this.view.getPannelloGioco().fermaAnimazioni();
                if (timerPulizia != null && timerPulizia.isRunning()) timerPulizia.stop();
                if (timerBot != null && timerBot.isRunning()) timerBot.stop();
                
                // Resetta il Model e torna al Menu
                this.model.resetPartita();
                this.view.mostraSchermata(Pannello.TipoPannello.MENU.name());
            }
        });
        
        
     // --- 3. AZIONI BOTTONI CARTE (SUD) ---
        for (int i = 0; i < 3; i++) {
            final int indiceCarta = i;
            addCartaClickListener(indiceCarta, e -> {
                boolean animazioneInCorso = this.view.getRootPane() != null 
                        && this.view.getRootPane().getGlassPane().isVisible();

                if (!this.model.isTurnoUmano() 
                        || animazioneInCorso 
                        || this.model.getTavolo().size() >= 4 
                        || indiceCarta >= this.model.getManoUmano().size()) {
                    return;
                }

                Carta cartaGiocata = this.model.getManoUmano().get(indiceCarta);
                int slotTavolo = this.model.getTavolo().size();

                AudioManager.getInstance().play("/audio/placeCard.wav");

                // Il controller chiede alla View solo di ANIMARE la giocata
                this.view.getPannelloGioco().animaGiocata(0, indiceCarta, cartaGiocata.toString(), slotTavolo, () -> {
                    // Callback: aggiorna il Model solo quando l'animazione è finita
                    if (this.model.getGiocatori().isEmpty()) return;
                    this.model.giocaCarta(model.getGiocatori().get(0), cartaGiocata);
                    gestisciAvanzamentoTurno();
                });
            });
        }
        
    }
    
    private void caricaOInizializzaProfilo() {
        Profilo p = GestoreProfilo.carica();
        if (p == null) {
            p = new Profilo("Giocatore");
            GestoreProfilo.salva(p);
        }
        this.model.setProfilo(p);
    }
    
    public void addCartaClickListener(int indiceCarta, ActionListener listener) { 
        if (indiceCarta >= 0 && indiceCarta < this.view.getPannelloGioco().getBottoniCarteMano().length) {
            // Attacca il listener al bottone interno corrispondente (0, 1 o 2)
            this.view.getPannelloGioco().getBottoniCarteMano()[indiceCarta].addActionListener(listener);
        }
    }
    
    public void gestisciAvanzamentoTurno() {
    	// CASO 1: Tutte e 4 le carte sono sul tavolo (Mano completata)
    	if (this.model.getTavolo().size() == 4) {
    	    timerPulizia = new Timer(1500, e -> {
    	        if (this.model.getGiocatori().isEmpty()) return;

    	        AudioManager.getInstance().play("/audio/sweepTable.wav");

    	        boolean ciSonoCarteDaPescare = !this.model.getMazzo().isEmpty();
    	        int idVincitore = this.model.getIdVincitoreMano();

    	        // 1. Anima le 4 carte del tavolo verso il mazzetto del vincitore
    	        this.view.getPannelloGioco().animaManoVinta(idVincitore, () -> {
    	            if (this.model.getGiocatori().isEmpty()) return;

    	            if (ciSonoCarteDaPescare) {
    	                this.view.getPannelloGioco().setNascondiTerzaCarta(true);
    	            }

    	            // 2. Aggiorna i punti nel Model e fa apparire il mazzetto aggiornato
    	            this.model.risolviMano();

    	            Runnable proseguiTurno = () -> {
    	                if (this.model.getGiocatori().isEmpty()) return;

    	                if (this.model.isFinita()) {
    	                    Timer timerFinePartita = new Timer(600, ev -> {
    	                        view.getPannelloGioco().mostraPopupFinePartita();
    	                        this.model.resetPartita();
    	                        this.view.mostraSchermata(Pannello.TipoPannello.MENU.name());
    	                    });
    	                    timerFinePartita.setRepeats(false);
    	                    timerFinePartita.start();
    	                } else if (!this.model.isTurnoUmano()) {
    	                    gestisciAvanzamentoTurno();
    	                }
    	            };

    	            // 3. Se il mazzo non è vuoto, anima la pescata a catena
    	            if (ciSonoCarteDaPescare) {
    	                this.view.getPannelloGioco().animaPescata(idVincitore, proseguiTurno);
    	            } else {
    	                proseguiTurno.run();
    	            }
    	        });
    	    });
    	    timerPulizia.setRepeats(false);
    	    timerPulizia.start();
    	}
        
     // CASO 2: La mano non è finita e tocca a un Bot
        else if (!this.model.isTurnoUmano() && !this.model.isFinita()) {
            timerBot = new Timer(800, e -> {
                if (this.model.getGiocatori().isEmpty()) return;

                GiocatoreIA botCorrente = (GiocatoreIA) this.model.getGiocatoreCorrente();
                Carta cartaBot = botCorrente.selezionaCartaDaGiocare(model); // modifica-----------------
                
                int idBot = this.model.getGiocatori().indexOf(botCorrente); // 1 = Ovest, 2 = Nord, 3 = Est
                int indiceCartaBot = botCorrente.getMano().indexOf(cartaBot); // <--- indice reale (0, 1 o 2)
                int slotTavolo = this.model.getTavolo().size();

                AudioManager.getInstance().play("/audio/placeCard.wav");

                // Animazione richiesta alla View
                this.view.getPannelloGioco().animaGiocata(idBot, indiceCartaBot, cartaBot.toString(), slotTavolo, () -> {
                	if (this.model.getGiocatori().isEmpty()) return; 
                	this.model.giocaCarta(botCorrente, cartaBot);
                    gestisciAvanzamentoTurno();
                });
            });
            timerBot.setRepeats(false);
            timerBot.start();
        }
        
    }
    
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // 1. Instanziamo il Model
            Partita model = new Partita();

            // 2. Instanziamo la View (il Frame)
            FinestraGiocoJBriscola view = new FinestraGiocoJBriscola();

            // 3. Instanziamo il Controller che collega tutto
            new JBriscola(model, view);

            // 4. Mostriamo la finestra
            view.setVisible(true);
        });
        
    }
}