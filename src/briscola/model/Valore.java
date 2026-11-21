package briscola.model;

/**
 * Rappresenta i dieci valori delle carte nel gioco della Briscola.
 * Ogni costante associa al valore il punteggio corrispondente, la forza gerarchica
 * di presa e una rappresentazione numerica a due cifre.
 */
public enum Valore {
	
	DUE(0,1,"02"),
	QUATTRO(0,2,"04"),
	CINQUE(0,3,"05"),
	SEI(0,4,"06"),
	SETTE(0,5,"07"),
	FANTE(2,6,"08"),
	CAVALLO(3,7,"09"),
	RE(4,8,"10"),
	TRE(10,9,"03"),
	ASSO(11,10,"01");
	
	private final int punti;
	private final int forza;
	private final String inCifre;
	
	/**
	 * Costruisce una costante di valore associando punti, forza e codice numerico
	 * 
	 * @param punti il valore in punti della carta ai fini del punteggio finale
	 * @param forza il grado di forza usato per determinare la presa nella mano
	 * @param inCifre la stringa a due cifre che identifica numericamente la carta
	 */
	Valore(int punti, int forza, String inCifre){
		this.punti=punti;
		this.forza=forza;
		this.inCifre= inCifre;
	}
	/**
	 * Restituisce il punteggio associato al valore della carta.
	 * 
	 * @return i punti assegnati dalla carta
	 */
	public int getPunti() {
		return punti;
	}
	/**
	 * Restituisce la forza gerarchica della carta, utilizzata per stabilire
	 * quale carta vince la mano a parità di seme.
	 * 
	 * @return il grado di forza della carta
	 */
	public int getForza() {
		return forza;
	}
	
	/**
	 * Restituisce la rappresentazione numerica a due cifre del valore
	 * 
	 * @return la stringa a due cifre corrispondente al valore
	 */
	public String getCifra() {
		return inCifre;
	}
		

}
