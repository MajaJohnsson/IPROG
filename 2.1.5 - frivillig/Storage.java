import java.io.Serializable;

/**
 * Ett meddelande som skickas som ett objekt över en objektström. Innehåller vem som
 * skickar och en bild, kodad som PNG i en byte-array.
 *
 * Klassen måste vara likadan (samma paket, fält och serialVersionUID) på både klient
 * och server, annars går objektet inte att ta emot.
 */
public class Storage implements Serializable {
    private static final long serialVersionUID = 1L;

    public String name;
    public String email;
    public byte[] image;   // Bilden som PNG

    public Storage(String name, String email, byte[] image) {
        this.name = name;
        this.email = email;
        this.image = image;
    }
}