import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.internet.InternetAddress;

public class EpostReceiver {

    private String epostserver;
    private int portnumber;
    private String username;
    private String password;

    public static void main (String[] args) {
        EpostReceiver program = new EpostReceiver();

        program.epostserver = args[0];
        program.portnumber = Integer.parseInt(args[1]);
        program.username = args[2];
        program.password = args[3];
        

        try (BufferedReader keyboardReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            System.out.println("Detta kan göras: \n 1. Visa innehåll \n 2. Visa innehåll i ett meddelande \n Ange 1 eller 2 för vad du vill göra!");

            String choice = keyboardReader.readLine().trim();

            if (choice.equals("1")) {
                program.printAllMessagesInfo();
            } else if (choice.equals("2")) {
                program.printMessageContent(keyboardReader);
            }

        } catch (IOException e) {
            System.out.println("Kunde inte läsa in svaret");
        }

    }

    public void printMessageContent (BufferedReader keyboardReader) throws IOException {
        System.out.println("Ange meddelande nummer som du vill visa innehållet i: ");

        int messageNumber = Integer.parseInt(keyboardReader.readLine().trim());

        Properties properties = new Properties();
        properties.put("mail.imaps.connectiontimeout", "10000");
        properties.put("mail.imaps.timeout", "10000");

        Session session = Session.getInstance(properties);
        try (Store store = session.getStore("imaps")) {
            store.connect(epostserver, portnumber, username, password);
            try (Folder inbox = store.getFolder("INBOX")) {
                inbox.open(Folder.READ_ONLY);
                int amount = inbox.getMessageCount();
                Message[] message = inbox.getMessages(Math.max(1, amount - 9), amount);
                for (Message m : message) {
                    m.getMessageNumber();
                    if (m.getMessageNumber() == messageNumber) {
                        String content = getMessage(m);
                        String text = removeHtmlTags(content);
                        System.out.println("Innehåll: " + text);
                    }
                }
            } 
        } catch (MessagingException e) {
            System.out.println("Kunde inte ansluta till servern: " + e.getCause() + " " + e.getMessage());
        }
    }

    //visa lista över senaste meddelanden, med avsändare, ämne och datum
    public void printAllMessagesInfo () {
        Properties properties = new Properties();
        properties.put("mail.imaps.connectiontimeout", "10000");
        properties.put("mail.imaps.timeout", "10000");

        Session session = Session.getInstance(properties);
        try (Store store = session.getStore("imaps")) {
            store.connect(epostserver, portnumber, username, password);
            try (Folder inbox = store.getFolder("INBOX")) {
                inbox.open(Folder.READ_ONLY);
                int amount = inbox.getMessageCount();
                Message[] message = inbox.getMessages(Math.max(1, amount - 9), amount);
                for (Message m : message) {
                    InternetAddress text = (InternetAddress) m.getFrom()[0];
                    String from = text.toUnicodeString();
                    System.out.println("Meddelande: " + m.getMessageNumber());
                    System.out.println("Datum: " + m.getSentDate());
                    System.out.println("Från: " + from);
                    System.out.println("Ämne: " + m.getSubject());
                    System.out.println(" ");
                }
            } 
        } catch (MessagingException e) {
            System.out.println(username + password);
            System.out.println("Kunde inte ansluta till servern: " + e.getCause() + " " + e.getMessage());
        }
    }

    //visa innehållet i ett meddelande som användaren väljer
    public static String getMessage (Part part) {
        try {
            if (part.isMimeType("text/plain")) {
                return (String) part.getContent();
            } else if (part.getContent() instanceof Multipart parts) {
                for (int i = 0; i < parts.getCount(); i++) {
                    String text = getMessage(parts.getBodyPart(i));
                    if (!text.isEmpty()) {
                        return text;
                    }
                }
            }
        } catch (MessagingException me) {
            System.out.println("Felmeddelande: ");
        } catch (IOException e) {
            System.out.println("Felmeddelande: ");
        }
        return "";
    }

    //visa meddelande med html - regex för att ta bort taggarna och få fram texten
    public String removeHtmlTags (String html) {
        String text = html.replaceAll("<[^>]*>", "");
        return text;
    }

}