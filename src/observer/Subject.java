package observer;

/**
 * A interface para o padrão Subject (ou Observable).
 */
public interface Subject {
    /**
     * Regista um novo observador.
     * @param o o observador a registar
     */
    void registerObserver(Observer o);

    /**
     * Remove um observador existente.
     * @param o o observador a remover
     */
    void removeObserver(Observer o);

    /**
     * Notifica todos os observadores registados de uma mudança.
     */
    void notifyObservers();
}
