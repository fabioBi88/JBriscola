package briscola.view;

import java.awt.*;
import java.util.Observable;
import java.util.Observer;
import javax.swing.*;

import briscola.model.Partita;
import briscola.model.Profilo;

/**
 * Pannello dedicato alla visualizzazione e gestione del profilo giocatore.
 * <p>
 * Permette di modificare nickname e avatar (quando il profilo è nuovo o resettato),
 * consultare le statistiche delle partite e tornare al menu principale.
 */
@SuppressWarnings("deprecation")
public class PannelloProfilo extends Pannello implements Observer {

    private JTextField txtNickname;
    private JLabel lblAvatarPreview;
    private JButton btnAvatarPrec;
    private JButton btnAvatarSucc;

    private JLabel lblPartiteVinte;
    private JLabel lblPartitePerse;
    private JLabel lblPartiteGiocate;
    private JLabel lblPercentualeVittorie;

    private JButton btnSalva;
    private JButton btnReset;
    private JButton btnTornaMenu;

    private final String[] avatarDisponibili;
        
    private int indiceAvatarCorrente;

    /**
     * Costruisce il pannello profilo con sfondo dedicato, sezione dati/avatar,
     * sezione statistiche e pulsanti di azione.
     */
    public PannelloProfilo() {
    	super("/images/sfondoProfilo.png");
    	
    	// Inizializza l'elenco degli avatar e l'indice iniziale prima di creare la grafica
        this.avatarDisponibili = new String[] {
            "/images/avatars/avatar1.png",
            "/images/avatars/avatar2.png",
            "/images/avatars/avatar3.png",
            "/images/avatars/default.png"
        };
        this.indiceAvatarCorrente = 0;
        
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel lblTitolo = new JLabel("PROFILO GIOCATORE", SwingConstants.CENTER);
        lblTitolo.setFont(new Font("Arial", Font.BOLD, 22));
        add(lblTitolo, BorderLayout.NORTH);

        JPanel pannelloCentrale = new JPanel(new GridLayout(1, 2, 20, 0));
        pannelloCentrale.setOpaque(false);
        pannelloCentrale.add(creaSezioneModifica());
        pannelloCentrale.add(creaSezioneStatistiche());
        add(pannelloCentrale, BorderLayout.CENTER);

        JPanel pannelloSotto = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pannelloSotto.setOpaque(false);
        btnSalva = super.creaBottoneStilizzato("Salva Modifiche");
        btnReset = super.creaBottoneStilizzato("Resetta Profilo");
        btnTornaMenu = super.creaBottoneStilizzato("Torna al Menu");
        
        pannelloSotto.add(btnSalva);
        pannelloSotto.add(btnReset);
        pannelloSotto.add(btnTornaMenu);
        add(pannelloSotto, BorderLayout.SOUTH);

    }

    /**
     * Crea la scheda per modificare nickname e selezionare l'avatar.
     * 
     * @return panel Dati Personali
     */
    private JPanel creaSezioneModifica() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(creaBordoSezione("Dati Personali"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font fontEtichette = new Font("Arial", Font.BOLD, 17);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblNick = new JLabel("Nickname:");
        lblNick.setFont(fontEtichette);
        panel.add(lblNick, gbc);

        txtNickname = new JTextField(12);
        txtNickname.setFont(new Font("Arial", Font.PLAIN, 17));
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(txtNickname, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblAv = new JLabel("Avatar:");
        lblAv.setFont(fontEtichette);
        panel.add(lblAv, gbc);

        JPanel avatarBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        avatarBox.setOpaque(false); // Evita il riquadro grigio dietro alle frecce
        btnAvatarPrec = new JButton("<");
        btnAvatarSucc = new JButton(">");
        btnAvatarPrec.setFont(new Font("Arial", Font.BOLD, 16));
        btnAvatarSucc.setFont(new Font("Arial", Font.BOLD, 16));
        
        lblAvatarPreview = new JLabel("", SwingConstants.CENTER);
        lblAvatarPreview.setPreferredSize(new Dimension(85, 85));
        lblAvatarPreview.setBorder(BorderFactory.createLineBorder(new Color(160, 175, 190), 2));

        avatarBox.add(btnAvatarPrec);
        avatarBox.add(lblAvatarPreview);
        avatarBox.add(btnAvatarSucc);

        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(avatarBox, gbc);

        aggiornaAnteprimaAvatar();
        return panel;
    }
    
    /**
     * Crea la scheda con le statistiche di gioco del profilo.
     * 
     * @return panel Statistiche
     */
    private JPanel creaSezioneStatistiche() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 18));
        panel.setBackground(Color.WHITE); // Sfondo scheda bianco pulito
        panel.setBorder(creaBordoSezione("Statistiche"));

        Font fontEtichette = new Font("Arial", Font.PLAIN, 17);
        Font fontValori = new Font("Arial", Font.BOLD, 19);

        JLabel lbl1 = new JLabel("Partite Vinte:");
        lbl1.setFont(fontEtichette);
        panel.add(lbl1);

        lblPartiteVinte = new JLabel("0", SwingConstants.RIGHT);
        lblPartiteVinte.setFont(fontValori);
        lblPartiteVinte.setForeground(new Color(34, 139, 34)); // Verde per le vittorie
        panel.add(lblPartiteVinte);

        JLabel lbl2 = new JLabel("Partite Perse:");
        lbl2.setFont(fontEtichette);
        panel.add(lbl2);

        lblPartitePerse = new JLabel("0", SwingConstants.RIGHT);
        lblPartitePerse.setFont(fontValori);
        lblPartitePerse.setForeground(new Color(180, 40, 40)); // Rosso per le sconfitte
        panel.add(lblPartitePerse);

        JLabel lbl3 = new JLabel("Partite Giocate:");
        lbl3.setFont(fontEtichette);
        panel.add(lbl3);

        lblPartiteGiocate = new JLabel("0", SwingConstants.RIGHT);
        lblPartiteGiocate.setFont(fontValori);
        panel.add(lblPartiteGiocate);

        JLabel lbl4 = new JLabel("% Vittorie:");
        lbl4.setFont(fontEtichette);
        panel.add(lbl4);

        lblPercentualeVittorie = new JLabel("0%", SwingConstants.RIGHT);
        lblPercentualeVittorie.setFont(fontValori);
        lblPercentualeVittorie.setForeground(new Color(35, 55, 75));
        panel.add(lblPercentualeVittorie);

        return panel;
    }
    
    /**
     * Scorre in modo circolare l'elenco degli avatar disponibili.
     * 
     * @param direzione intero (1 o -1) per scorrere gli avatar a destra o sinistra
     */
    public void cambiaAvatar(int direzione) {
        indiceAvatarCorrente += direzione;
        if (indiceAvatarCorrente < 0) {
            indiceAvatarCorrente = avatarDisponibili.length - 1;
        } else if (indiceAvatarCorrente >= avatarDisponibili.length) {
            indiceAvatarCorrente = 0;
        }
        aggiornaAnteprimaAvatar();
    }

    /**
     * Carica e ridimensiona l'immagine dell'avatar attualmente selezionato.
     */
    private void aggiornaAnteprimaAvatar() {
        String path = avatarDisponibili[indiceAvatarCorrente];
        java.net.URL imgURL = getClass().getResource(path);

        if (imgURL != null) {
            ImageIcon icona = new ImageIcon(imgURL);
            Image img = icona.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            lblAvatarPreview.setIcon(new ImageIcon(img));
            lblAvatarPreview.setText(""); // Pulisce eventuale testo
        } else {
            lblAvatarPreview.setIcon(null);
            lblAvatarPreview.setText("Img " + (indiceAvatarCorrente + 1));
            System.err.println("Immagine non trovata nel classpath: " + path);
        }
    }
    
    /**
     * Aggiorna i dati del profilo quando viene notificato un cambiamento su {@link Partita}.
     */
    @Override
    public void update(Observable o, Object arg) {
        if (o instanceof Partita) {
            Partita partita = (Partita) o;
            if (partita.getProfilo() != null) {
                caricaDatiProfilo(partita.getProfilo());
            }
        }
    }
    
    /**
     * Abilita o disabilita la modifica di nickname e avatar.
     * 
     * @param abilitati {@code true} per consentire la modifica, {@code false} per bloccarla
     */
    public void impostaCampiModificabili(boolean abilitati) {
        txtNickname.setEnabled(abilitati);
        btnAvatarPrec.setEnabled(abilitati);
        btnAvatarSucc.setEnabled(abilitati);
    }
    
    /**
     * Popola campi e statistiche a partire da un oggetto {@link Profilo}.
     * 
     * @param profilo profilo da visualizzare nel pannello
     */
    public void caricaDatiProfilo(Profilo profilo) {
        if (profilo == null) return;
        
        // 1. Carica i dati effettivi del Model
        txtNickname.setText(profilo.getNickname());
        lblPartiteVinte.setText(String.valueOf(profilo.getPartiteVinte()));
        lblPartitePerse.setText(String.valueOf(profilo.getPartitePerse()));
        lblPartiteGiocate.setText(String.valueOf(profilo.getPartiteGiocate()));
        lblPercentualeVittorie.setText(profilo.getPercentualeVittorie());

        for (int i = 0; i < avatarDisponibili.length; i++) {
            if (avatarDisponibili[i].equals(profilo.getAvatarPath())) {
                indiceAvatarCorrente = i;
                break;
            }
        }
        aggiornaAnteprimaAvatar();
        
        // 2. Consente la modifica solo se il profilo è ancora quello iniziale non giocato
        boolean eProfiloNuovo = profilo.getNickname().equalsIgnoreCase("Giocatore") && profilo.getPartiteGiocate() == 0;
        impostaCampiModificabili(eProfiloNuovo);
    }

    /**
     * Restituisce il nickname inserito dall'utente senza spazi esterni.
     * 
     * @return nickname inserito
     */
    public String getNicknameInserito() { return txtNickname.getText().trim(); }
   
    /**
     * Restituisce il percorso dell'avatar attualmente selezionato.
     * 
     * @return percorso risorsa dell'avatar
     */
    public String getAvatarSelezionato() { return avatarDisponibili[indiceAvatarCorrente]; }
    
    /**
     * Restituisce il pulsante di salvataggio del profilo.
     * 
     * @return pulsante Salva Modifiche
     */
    public JButton getBtnSalva() { return btnSalva; }
    
    /**
     * Restituisce il pulsante di reset del profilo.
     * 
     * @return pulsante Resetta Profilo
     */
    public JButton getBtnReset() { return btnReset; }
    
    /**
     * Restituisce il pulsante per tornare al menu principale.
     * 
     * @return pulsante Torna al Menu
     */
    public JButton getBtnTornaMenu() { return btnTornaMenu; }

	/**
	 * Restituisce il pulsante per scorrere la lista avatar indietro
	 * 
	 * @return pulsante Avatar Precedente
	 */
    public JButton getBtnAvatarPrec() {
		return btnAvatarPrec;
	}
    
    /**
     * Restituisce il pulsante per scorrere la lista avatar in avanti
     * 
     * @return pulsante Avatar Successivo
     */
	public JButton getBtnAvatarSucc() {
		return btnAvatarSucc;
	}
}