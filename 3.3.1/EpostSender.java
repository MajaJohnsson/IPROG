
import java.util.Properties;
import jakarta.mail.Authenticator;
import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.SendFailedException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class EpostSender {
    //private String from;
    private String to;
    private String subject;
    private String text;

    private String epostserver;
    private int port;
    private String username;
    private String password;

    public static void main (String[] args) {
        try {
            EpostSender program = new EpostSender();
            program.epostserver = args[0];
            program.port = Integer.parseInt(args[1]);
            program.username = args[2];
            program.to = args[3];
            program.subject = args[4];
            program.text = args[5];
            System.out.println("Skriv in lösenord: ");
            program.readPassword();

            if (program.password == null || program.password.isBlank()) {
                program.sendMessageWithoutPassword();
            } else {
                program.sendMessageWithPassword();
            }

        } catch (NumberFormatException e) {
            System.out.println("Kunde inte läsa in uppgifterna");
        }
    }

    public void readPassword () {
        //AI användes för att förstå hur man kan göra om char[] till en string
        password = new String(System.console().readPassword());
    }

    public void sendMessageWithPassword () {
        try {

            Properties properties = new Properties();
            properties.put("mail.smtp.host", epostserver);
            properties.put("mail.smtp.port", port);
            properties.put("mail.smtp.auth", true);
            if (port == 465) {
                properties.put("mail.smtp.ssl.enable", "true");
                properties.put("mail.smtp.starttls.enable", "false");
                properties.put("mail.smtp.starttls.required", "false");
            } else if (port == 587) {
                properties.put("mail.smtp.ssl.enable", "false");
                properties.put("mail.smtp.starttls.enable", "true");
                properties.put("mail.smtp.starttls.required", "true");
            }

            properties.put("mail.smtp.connectiontimeout", "10000");
            properties.put("mail.smtp.timeout", "10000");
            properties.put("mail.smpt.writetimeout", "10000");

            Session session = Session.getInstance(properties, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message. setSubject(subject, "UTF-8");
            message.setText(text, "UTF-8");
            Transport.send(message);

        } catch (AddressException e) {
            System.out.println("Meddelandet kunde inte skickas; felaktig adress");
        } catch (AuthenticationFailedException e) {
            System.out.println("Meddelandet kunde inte skickas; felaktigt användarnamn eller lösenord");
        } catch (SendFailedException e) {
            System.out.println("Meddelandet kunde inte skickas; adress mottogs inte av server " + e.getNextException());
        } catch (MessagingException e) {
            System.out.println("Meddelandet kunde inte skickas; " + e.getCause());
        }

    }

    public void sendMessageWithoutPassword () {
        try {

            Properties properties = new Properties();
            properties.put("mail.smtp.host", epostserver);
            properties.put("mail.smtp.port", port);
            properties.put("mail.smtp.auth", false);
            //if (port == 465) {
                //properties.put("mail.smtp.ssl.enable", "true");
            //} else if (port == 587) {
            properties.put("mail.smtp.starttls.enable", "false");
            //}
            properties.put("mail.smtp.starttls.required", "false");

            properties.put("mail.smtp.connectiontimeout", "10000");
            properties.put("mail.smtp.timeout", "10000");
            properties.put("mail.smpt.writetimeout", "10000");

            Session session = Session.getInstance(properties, null);

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message. setSubject(subject, "UTF-8");
            message.setText(text, "UTF-8");
            Transport.send(message);

            System.out.println("Meddelandet skickades");

        } catch (AddressException e) {
            System.out.println("Meddelandet kunde inte skickas; felaktig adress");
        } catch (AuthenticationFailedException e) {
            System.out.println("Meddelandet kunde inte skickas; felaktigt användarnamn eller lösenord");
        } catch (SendFailedException e) {
            System.out.println("Meddelandet kunde inte skickas; adress mottogs inte av server " + e.getNextException());
        } catch (MessagingException e) {
            System.out.println("Meddelandet kunde inte skickas; " + e.getCause());
        }

    }
}