package briscola.view;

import java.awt.Point;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 * Classe di supporto responsabile della gestione tecnica delle animazioni grafiche
 * sopra la finestra principale dell'applicazione.
 * <p>
 * Incapsula il ciclo di vita del {@code GlassPane} (il livello trasparente sovrapposto
 * all'intera interfaccia dal {@link JRootPane}), del {@link Timer} Swing e la cinematica 
 * del movimento tramite coordinate assolute e interpolazione lineare, senza interferire 
 * con i {@link java.awt.LayoutManager} sottostanti.
 */
public class GestoreAnimazioni {

    /**
     * Componente grafico di riferimento utilizzato per risalire al {@link JRootPane}
     * della finestra ospitante.
     */
    private final JComponent contenitore;

    /**
     * Riferimento al timer dell'animazione attualmente in esecuzione.
     * Viene tracciato per garantire che non esistano due animazioni sovrapposte
     * e per permetterne l'arresto immediato in caso di uscita dalla partita.
     */
    private Timer timerAttivo;

    /**
     * Costruisce un nuovo gestore delle animazioni ancorato a un componente Swing.
     *
     * @param contenitore il {@link JComponent} da cui ricavare il {@link JRootPane} e il relativo {@code GlassPane}
     */
    public GestoreAnimazioni(JComponent contenitore) {
        this.contenitore = contenitore;
    }

    /**
     * Recupera, configura e rende visibile il {@code GlassPane} della finestra principale
     * affinché possa ospitare le carte durante il movimento.
     *
     * @param alTermine callback eseguita immediatamente se la finestra non è ancora
     *                  agganciata a un {@link JRootPane} (può essere {@code null})
     * @return il {@link JPanel} corrispondente al {@code GlassPane} pronto all'uso,
     *         oppure {@code null} se il {@code RootPane} non è disponibile
     */
    public JPanel preparaGlassPane(Runnable alTermine) {
        JRootPane rootPane = SwingUtilities.getRootPane(contenitore);
        if (rootPane == null) {
            if (alTermine != null) alTermine.run();
            return null;
        }

        JPanel glassPane = (JPanel) rootPane.getGlassPane();
        // Disattiva il LayoutManager per consentire il posizionamento libero tramite setBounds/setLocation
        glassPane.setLayout(null);
        // Mantiene trasparente il livello per lasciare visibile il tavolo sottostante
        glassPane.setOpaque(false);
        // Rende attivo il GlassPane (che blocca anche eventuali clic accidentali durante l'animazione)
        glassPane.setVisible(true);
        return glassPane;
    }

    /**
     * Crea e avvia un nuovo {@link Timer} Swing sull'Event Dispatch Thread (EDT),
     * arrestando preventivamente un eventuale timer precedente ancora attivo.
     *
     * @param ritardoMs intervallo in millisecondi tra un fotogramma e il successivo
     * @param azione    il listener eseguito a ogni scatto del timer
     */
    public void avviaTimer(int ritardoMs, ActionListener azione) {
        if (timerAttivo != null) {
            timerAttivo.stop();
        }
        timerAttivo = new Timer(ritardoMs, azione);
        timerAttivo.start();
    }

    /**
     * Conclude in modo ordinato l'animazione corrente: arresta il timer, ripulisce
     * e nasconde il {@code GlassPane}, quindi invoca la callback di completamento.
     *
     * @param glassPane il pannello trasparente da svuotare e nascondere
     * @param alTermine l'azione da eseguire al termine dell'animazione (può essere {@code null})
     */
    public void chiudi(JPanel glassPane, Runnable alTermine) {
        // Arresta e azzera il timer PRIMA di eseguire alTermine, poiché la callback
        // potrebbe avviare immediatamente l'animazione successiva (es. presa -> pescata)
        if (timerAttivo != null) {
            timerAttivo.stop();
            timerAttivo = null;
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

    /**
     * Interrompe forzatamente qualsiasi animazione in corso senza eseguire alcuna callback.
     * Viene invocato quando l'utente abbandona la partita o torna al menu principale,
     * evitando che timer residui continuino a girare in background.
     */
    public void fermaTutto() {
        if (timerAttivo != null) {
            timerAttivo.stop();
            timerAttivo = null;
        }
        JRootPane rootPane = SwingUtilities.getRootPane(contenitore);
        if (rootPane != null) {
            JPanel glassPane = (JPanel) rootPane.getGlassPane();
            glassPane.removeAll();
            glassPane.setVisible(false);
            glassPane.repaint();
        }
    }
    
    /**
     * Converte le coordinate locali di un componente nel sistema di riferimento
     * globale del {@code GlassPane}.
     *
     * @param componente il componente di cui individuare la posizione
     * @param glassPane  il pannello trasparente di destinazione
     * @return il {@link Point} espresso nelle coordinate del {@code GlassPane}
     */
    public Point calcolaPosizione(JComponent componente, JPanel glassPane) {
        return SwingUtilities.convertPoint(
            componente.getParent(),
            componente.getLocation(),
            glassPane
        );
    }

    /**
     * Aggiorna la posizione di un componente applicando l'interpolazione lineare
     * tra il punto di partenza e quello di arrivo in base all'avanzamento.
     *
     * @param componente il componente grafico da spostare
     * @param inizio     coordinate di partenza
     * @param fine       coordinate di destinazione
     * @param progresso  valore normalizzato compreso tra {@code 0.0} (partenza) e {@code 1.0} (arrivo)
     */
    public void muovi(JComponent componente, Point inizio, Point fine, double progresso) {
        int x = (int) (inizio.x + progresso * (fine.x - inizio.x));
        int y = (int) (inizio.y + progresso * (fine.y - inizio.y));
        componente.setLocation(x, y);
    }
    
}