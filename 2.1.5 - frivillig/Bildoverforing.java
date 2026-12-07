import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

public class Bildoverforing {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 2000;

        if (args.length == 1) {
            port = Integer.parseInt(args[0]);
        } else if (args.length == 2) {
            host = args[0];
            port = Integer.parseInt(args[1]);
        }

        Bildoverforing program = new Bildoverforing();

        try (Socket socket = new Socket(host, port)) {
        
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            in.setObjectInputFilter(ObjectInputFilter.Config.createFilter("Storage;java.lang.*;[B;!*"));

            System.out.println("Ansluten till server på " + host + ":" + port);
            System.out.println("Skriv 1 för att välja en bild att skicka");
            BufferedReader keyboardReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

            while (true) {

                System.out.println("Skriv 1 för att välja en bild att skicka");
                String input = keyboardReader.readLine();
            
                if (input.equals("1")) {
                    program.chooseImage(out);
                }

                program.receiveImageFromServer(in);
            }

        } catch (IOException e) {
            System.out.println("Fel: kunde inte ansluta till server");

        }

    }

    //låta användaren välja en bild att skicka
    public void chooseImage (ObjectOutputStream out) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Välj en bild att skicka");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Bilder", "jpg", "jpeg", "png");
        fileChooser.setFileFilter(filter);

        int result = fileChooser.showOpenDialog(null);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {

                BufferedImage image = ImageIO.read(fileChooser.getSelectedFile());
                sendImageToServer(image, out);

            } catch (IOException e) {
                System.out.println("Fel: kunde inte läsa bildfilen");
            }
        }
    }

    //skicka bilden till chattserven, som skickar den vidare till alla anslutna klienter
    public void sendImageToServer (BufferedImage image, ObjectOutputStream out) {
        try {

            BufferedReader keyboardReader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

            System.out.println("Ange ditt användarnamn: ");
            String user = keyboardReader.readLine();

            System.out.println("Ange din epost: ");
            String email = keyboardReader.readLine();

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", bos);
            byte[] data = bos.toByteArray();

            Storage imageAsStorage = new Storage(user, email, data);

            out.writeObject(imageAsStorage);
            //out.flush();

        } catch (IOException e) {
            System.out.println("Fel: kunde inte skicka bild till server");
        }
    }

    //visa mottagna bilder för användaren, tillsammans med vem som skickade dem
    //ta emot i egen tråd, och uppdatera med swingutilities.invokeLater()
    //bild visas med jlabel och imageicon
    //stora bilder kan skalas med image.getscaledinstance()
    public void receiveImageFromServer (ObjectInputStream in) {
        try {

            Storage storage = (Storage)in.readObject();

            Thread thread = new Thread(() -> {
                try {
                    BufferedImage image = ImageIO.read(new ByteArrayInputStream(storage.image));
                    SwingUtilities.invokeLater(() -> {
                        Image scaledImage = image.getScaledInstance(300, 300, Image.SCALE_SMOOTH);
                        ImageIcon icon = new ImageIcon(scaledImage);
                        JLabel label = new JLabel(icon);
                        JOptionPane.showMessageDialog(null, label, "Mottagen bild", JOptionPane.PLAIN_MESSAGE);
                            
                        System.out.println("Bild skickad av: " + storage.name + " " + storage.email);
                    });
                } catch (IOException e) {
                    System.out.println("Fel: kunde inte läsa bild från server");
                }
            });
            thread.start();

        } catch (ClassNotFoundException e) {
            System.out.println("Fel: kunde inte läsa objekt från server");
        } catch (IOException e) {
            System.out.println("Fel: kunde inte ta emot bild från server");
        }

    }
    
}