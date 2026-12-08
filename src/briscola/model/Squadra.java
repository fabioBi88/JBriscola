package briscola.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Rappresenta una squadra composta da due giocatori all'interno della partita di Briscola.
 * Gestisce i componenti del team, il calcolo del punteggio complessivo e la verifica delle prese effettuate.
 */
public class Squadra {
	
	private String nome;
	private List<Giocatore> giocatori;
	
	/**
	 * Costruisce una nuova squadra con il nome e i due giocatori specificati.
	 * 
	 * @param nome il nome identificativo della squadra
	 * @param giocatoreUno il primo {@link Giocatore} della squadra
	 * @param giocatoreDue il secondo {@link Giocatore} della squadra
	 */
	public Squadra(String nome, Giocatore uno, Giocatore due) {
		
		this.nome=nome;
		this.giocatori= new ArrayList<>(List.of(uno, due));
	}
	
	@Override
	public String toString() {
		
		return nome+ " - "+ giocatori.get(0)+ " - "+giocatori.get(1); 
	}
	
	/**
	 * Calcola il punteggio totale della squadra sommando i punti accumulati
	 * nei pozzi dei due giocatori.
	 * 
	 * @return la somma dei punti della squadra
	 */
	public int getPuntggioSquadra() {
		
		return giocatori.stream().mapToInt(Giocatore::calcolaPunteggio).sum();
		
	}
	
	/**
	 * Verifica se il giocatore specificato fa parte di questa squadra.
	 * @param g il {@link Giocatore} da cercare
	 * @return {@code true} se il giocatore appartiene alla squadra, {@code false} altrimenti
	 */
	public boolean contieneGiocatore(Giocatore g) {
		
		return giocatori.contains(g);
	}
	
	/**
	 * Restituisce la lista dei giocatori che compongono la squadra.
	 * 
	 * @return la lista dei {@link Giocatore} del team
	 */
	public List<Giocatore> getGiocatori(){
		
		return giocatori;
	}
	
	/**
	 * Verifica se la squadra ha effettuato almeno una presa nel corso della partita.
	 * Permette alla View di mostrare il mazzetto delle prese anche quando i punti totalizzati sono zero.
	 * 
	 * @return {@code true} se almeno uno dei due giocatori ha carte nel pozzo, {@code false} altrimenti
	 */
	public boolean haFattoPrese() {
	    for (Giocatore g : giocatori) { 
	        if (g.getPozzo() != null && !g.getPozzo().isEmpty()) { 
	            return true; // Almeno un giocatore ha preso delle carte
	        }
	    }
	    return false;
	}
	

}
