package briscola.model;

import java.io.Serializable;

/**
 * Rappresenta il profilo di un utente con le relative statistiche di gioco
 * (partite vinte e perse) e il percorso dell'immagine avatar.
 * Implementa {@link Serializable} per consentire il salvataggio persistente su file.
 */
public class Profilo implements Serializable {
	
	// Identificatore per la serializzazione
    private static final long serialVersionUID = 1L;
    private static final String NICKNAME_DEFAULT = "Giocatore";
    private static final String AVATAR_DEFAULT = "/images/avatars/default.png";
	
	private String nickname;
	private int partiteVinte;
	private int partitePerse;
	private int partitePari;
	private String avatarPath;
	
	/**
	 * Costruisce un nuovo profilo utente con nickname e avatar specificati
	 * @param nickname il nome identificativo dell'utente
	 * @param avatarPath il percorso dell'immagine dell'avatar
	 */
	public Profilo(String nickname, String avatarPath) {
		
		this.nickname=nickname;
		this.setAvatarPath(avatarPath);
	}
	
	/**
	 * Costruisce un profilo con nickname e avatar predefiniti.
	 */
	public Profilo() {
		
	    this(NICKNAME_DEFAULT, AVATAR_DEFAULT);
	}
	
	/**
	 * Restituisce il nickname dell'utente
	 * @return il nickname associato al profilo
	 */
	public String getNickname() {
		return nickname;
	}
	
	/**
	 * Imposta un nuovo nickname per l'utente.
	 * 
	 * @param nickName il nuovo nickname da assegnare
	 */
	public void setNickname(String nickName) {
		this.nickname=nickName;
	}
	
	/**
	 * Restituisce il numero totale di partite vinte.
	 * 
	 * @return il conteggio delle vittorie
	 */
	public int getPartiteVinte() {
		return partiteVinte;
	}
	/**
	 * Restituisce il numero totale di partite perse.
	 * 
	 * @return il conteggio delle sconfitte
	 */
	public int getPartitePerse() {
		return partitePerse;
	}
	/**
	 * Restituisce il numero totale di partite giocate
	 * 
	 * @return il totale delle partite giocate
	 */
	public int getPartiteGiocate() {
		return partiteVinte+partitePerse+partitePari;
	}
	
	/**
	 * Calcola e formatta la percentuale di vittorie sul totale delle partite giocate.
	 *
	 * @return una stringa formattata con un decimale (es. {@code "50.0%"}), oppure {@code "0%"} se non sono state giocate partite
	 */
	public String getPercentualeVittorie() {
	    int giocate = getPartiteGiocate();
	    
	    // 1. Protezione contro il crash per divisione per zero
	    if (giocate == 0) {
	        return "0%";
	    }
	    
	    // 2. Cast a (double) per ottenere la divisione decimale corretta
	    double percentuale = ((double) getPartiteVinte() / giocate) * 100;
	    
	    // 3. Formattazione con un decimale
	    return String.format("%.1f%%", percentuale);
	}
	
	/**
	 * Incrementa di uno il contatore delle partite vinte.
	 */
	public void registraVittoria() {
		partiteVinte++;
	}
	
	/**
	 * Incrementa di uno il contatore delle partite perse.
	 */
	public void registraSconfitta() {
		partitePerse++;
	}
	
	public void registraParita() {
		partitePari++;
	}
	
	/**
	 * Restituisce il percorso dell'immagine avatar associata al profilo.
	 * 
	 * @return il percorso della risorsa immagine dell'avatar
	 */
	public String getAvatarPath() {
		return avatarPath;
	}
	
	/**
	 * Imposta il percorso dell'immagine avatar per il profilo.
	 * 
	 * @param avatarPath il nuovo percorso della risorsa immagine
	 */
	public void setAvatarPath(String avatarPath) {
		this.avatarPath = avatarPath;
	}
	
	/**
	 * Indica se il profilo è ancora quello iniziale (nickname predefinito e nessuna partita giocata).
	 *
	 * @return {@code true} se il profilo non è ancora stato personalizzato né usato
	 */
	public boolean isProfiloNuovo() {
	    return nickname.equalsIgnoreCase(NICKNAME_DEFAULT) && getPartiteGiocate() == 0;
	}
	
}
