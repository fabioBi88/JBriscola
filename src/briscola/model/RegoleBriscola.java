package briscola.model;

import java.util.Comparator;
import java.util.List;

/**
 * Classe di utilità che incapsula le regole di presa del gioco della Briscola.
 * Fornisce metodi statici per determinare la carta vincente in una mano
 * senza mantenere alcuno stato interno.
 */
public class RegoleBriscola {
	
	/**
	 * Costruttore privato: la classe espone solo metodi statici
	 * e non deve essere istanziata.
	 */
	private RegoleBriscola() {
	}
	
	/**
	 * Determina la carta vincente tra quelle giocate sul tavolo nella mano corrente,
	 * tenendo conto del seme di briscola e del seme dominante della mano.
	 * 
	 * @param carteGiocate la lista delle {@link Carta} presenti sul tavolo in ordine di giocata
	 * @param briscola la {@link Carta} che definisce il seme di briscola della partita
	 * @return la {@link Carta} che si aggiudica la mano
	 * @throws IllegalArgumentException se la lista delle carte giocate è {@code null} o vuota
	 */
	public static Carta determinaVincente(List<Carta> carteGiocate, Carta briscola) {
		
		if(carteGiocate==null || carteGiocate.isEmpty()) throw new IllegalArgumentException("Il tavolo non puo' essere vuoto");
		
		// ricerca tramite Stream<T>, se presente, della carta con seme di Briscola con il valore piu alto
		Carta vincente= carteGiocate.stream().filter(c->c.getSeme()==briscola.getSeme()).max((c1,c2)-> Integer.compare(c1.getForza(), c2.getForza())).orElse(null);
		
		if(vincente==null) {
			
			Seme mano= carteGiocate.get(0).getSeme();
			
			return carteGiocate.stream().filter(c->c.getSeme()==mano).max((c1,c2)-> Integer.compare(c1.getForza(), c2.getForza())).orElse(carteGiocate.get(0));
			
		}
		
		return vincente;
		
	}

}
