package briscola.view;

import java.io.BufferedInputStream;

import java.io.InputStream;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;


/**
 * Gestisce la riproduzione degli effetti sonori all'interno dell'applicazione.
 * Implementa il design pattern <b>Singleton</b> per garantire un punto di accesso
 * globale e univoco al sistema audio.
 */
public class AudioManager {

	private static AudioManager instance;

	/**
	 * Restituisce l'unica istanza di {@link AudioManager}, creandola al primo utilizzo.
	 * 
	 * @return l'istanza univoca di {@link AudioManager}
	 */
	public static AudioManager getInstance() {
		if (instance == null)
			instance = new AudioManager();
		return instance;
	}
	
	/**
	 * Costruttore privato per impedire l'istanziazione diretta dall'esterno
	 * e garantire il rispetto del pattern Singleton.
	 */
	private AudioManager() {

	}
	/**
	 * Carica e riproduce una risorsa audio dal classpath dell'applicazione.
	 * Se il file non viene trovato, stampa un messaggio di errore senza interrompere l'esecuzione.
	 *
	 * @param filename filename il percorso della risorsa audio nel classpath 
	 */
	public void play(String filename) {
	    try {
	        // Carica la risorsa dal Classpath
	        InputStream rawStream = getClass().getResourceAsStream(filename); // variazione per fare in modo che venga cercato nella cartella src
	        
	        // CORREZIONE CRASH: Se il file non esiste, interrompi il metodo ed evita il crash!
	        if (rawStream == null) {
	            System.err.println("ERRORE AUDIO: File non trovato al percorso -> " + filename);
	            return;
	        }

	        InputStream in = new BufferedInputStream(rawStream);
	        AudioInputStream audioIn = AudioSystem.getAudioInputStream(in);
	        Clip clip = AudioSystem.getClip();
	        clip.open(audioIn);
	        clip.start();

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
}

