import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.MenuBar;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.HashSet;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.border.Border;

public class Start {
    private String myPort;
    private String toAddress;
    private String toPort;
    private Paper paper;

    public Start (Paper paper) {
        this.paper = paper;
    }

    public static void main (String [] args) {
        Draw draw = new Draw();
        Paper paper = draw.getPaper();

        Start program = new Start(paper);
        
        paper.setStart(program);

        program.myPort = args[0];
        program.toAddress = args[1];
        program.toPort = args[2];

        program.recieveDatagram();

    }

    //gör om punkten till en sträng
    public String transformPoint (Point p) {
        String message = p.x + " " + p.y;

        return message;
    }

    //gör om meddelandet till punkter och ritar upp dessa på ritytan
    public void drawPoint (String message) {
        String[] xy = message.split(" ");
        Point p = new Point(Integer.parseInt(xy[0]), Integer.parseInt(xy[1]));

        //skickar till paper för att rita upp
        paper.recievePoint(p);
    
    }

    //skickar punkterna till mottagaren
    public void sendDatagram (Point p) {
        try (DatagramSocket sendSocket = new DatagramSocket()) {
            
            String message = transformPoint(p);

            byte[] data = message.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            sendSocket.send(new DatagramPacket(data, data.length, InetAddress.getByName(toAddress), Integer.parseInt(toPort)));

        } catch (SocketException e) {
            System.out.println("Felmeddelande: Kunde inte starta socket - skicka");
        } catch (IOException e) {
            System.out.println("Felmeddelande: Kunde inte skicka punkterna");
        } 
    }

    //tar emot paketet av punkter
    public void recieveDatagram () {
        Thread thread = new Thread(() -> {

            try (DatagramSocket socketRecieve = new DatagramSocket(Integer.parseInt(myPort))) {

                while (true) {
                    byte[] buf = new byte[8192];
                    DatagramPacket p = new DatagramPacket(buf, buf.length);
                    socketRecieve.receive(p);
                    String message = new String(p.getData(), 0, p.getLength(), java.nio.charset.StandardCharsets.UTF_8);
                    drawPoint(message);
                }

            } catch (SocketException e) {
                System.out.println("Felmeddelande: Kunde inte starta socket - ta emot");
            } catch (IOException e) {
                System.out.println("Felmeddelande: Kunde inte ta emot punkterna");
            }
        });

        thread.start();

    }

}

//Fönstret
class Draw extends JFrame {
    private final Paper paper;
    private final Chatt chatt;
    private final Functions functions;

    public static void main(String[] args) {
        new Draw();
    }

    public Draw() {
        super("Ritprogram");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        //lägger till rityta
        paper = new Paper();

        //lägger till chatt
        chatt = new Chatt();

        //lägger till meny
        functions = new Functions();

        setLayout(new BorderLayout());
        add(paper, BorderLayout.CENTER);
        add(chatt, BorderLayout.EAST);
        add(functions, BorderLayout.NORTH);

        getRootPane().setBorder(BorderFactory.createLineBorder(Color.decode("#d0eaff"), 7));
        setTitle("Ritprogram med chattfunktion");
        setSize(640, 480);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public Paper getPaper() {
        return paper;
    }
}

//?
//Toolbar?
class Functions extends JToolBar {

    public Functions() {

        JButton undo = new JButton("Ångra");
        JButton clean = new JButton("Rensa");
        JButton brushColor = new JButton("Färg");
        JButton brushSize = new JButton("Storlek");

        add(undo);
        add(clean);
        add(brushColor);
        add(brushSize);
    }


}

class Chatt extends JPanel {

    private Start program;

    public void setStart(Start program) {
        this.program = program;
    }

    public Chatt() {
        //AI användes för att byta ut Color till att använda hexakoder
        setBackground(Color.decode("#f3f3f3"));
        setPreferredSize(new Dimension(260, 480));
        setLayout(new BorderLayout());

        //AI användes för att lägga till en border
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY), BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JTextField textField = new JTextField(16);
        add(textField, BorderLayout.SOUTH);
    }

}

//Ritytan
class Paper extends JPanel {

    private final Set<Point> punkter = new HashSet<>();

    private Start program;

    public void setStart(Start program) {
        this.program = program;
    }

    public Paper() {
        setBackground(Color.white);
        setPreferredSize(new Dimension(400, 480));
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent me) { 
                addPoint(me.getPoint()); 
                sendPoint(me.getPoint());
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent me) { 
                addPoint(me.getPoint()); 
                sendPoint(me.getPoint());
            }
        });
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.black);
        for (Point p : punkter) g.fillOval(p.x, p.y, 2, 2);
    }

    private void addPoint(Point p) {
        punkter.add(p);
        repaint();
    }

    public void sendPoint(Point p) {
        program.sendDatagram(p);
    }

    public void recievePoint(Point p) {
        javax.swing.SwingUtilities.invokeLater(() -> addPoint(p));
    }
}