import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.MenuBar;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.IOException;
import java.lang.reflect.Array;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JList;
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
        functions = new Functions(paper);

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

class Functions extends JToolBar {

    Paper paper;

    public Functions(Paper paper) {
        this.paper = paper;

        JButton undo = new JButton("Ångra");
        JButton clean = new JButton("Rensa");

        String colors[] = {"Rosa", "Grön", "Svart", "Lila", "Orange"};
        Integer sizes[] = {1, 2, 4, 8};
        JComboBox<String> brushColor = new JComboBox<String>(colors);
        JComboBox<Integer> brushSize = new JComboBox<Integer>(sizes);

        //AI användes för att förstå hur man ska lägga till en actionListener när det inte finns en "deklarerad" variabel som är toolbar
        undo.addActionListener(this::buttonAction);
        clean.addActionListener(this::buttonAction);
        brushColor.addActionListener(this::buttonAction);
        brushSize.addActionListener(this::buttonAction);

        add(undo);
        add(clean);
        add(brushColor);
        add(brushSize);
    }

    public void buttonAction (ActionEvent e) {
        if (e.getActionCommand().equals("Ångra")) {
            undo();
        } else if (e.getActionCommand().equals("Rensa")) {
            clean();
        } else if (e.getActionCommand().equals("Färg")) {
            changeBrushColor();
        } else if (e.getActionCommand().equals("Storlek")) {
            changeBrushSize();
        }
    }

    public void undo () {
        paper.deleteTenPoints();
    }

    public void clean () {
        paper.deleteAllPoints();
        //TODO punkterna försvinner först när man interagerar med paper
        //få upp en varning att det inte går att ångra
    }

    public void changeBrushColor () {
        //TODO all färg ändras till samma färg
        //och färgen är hårdkodad
        paper.setBrushColor(Color.pink);
    }

    public void changeBrushSize () {
        //TODO alla puntker ändras
        paper.setBrushSize(5);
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
    //kan använda JSON för att ordna upp gränssnittet i chatten

}

//Ritytan
class Paper extends JPanel {

    private final Set<Point> points = new HashSet<>();
    private LinkedList<Point> latestPoints = new LinkedList<>();
    private Color brushColor = Color.BLACK;
    private int[] brushSize = {2, 2};

    private Start program;

    public void setStart (Start program) {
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

    protected void paintComponent (Graphics g) {
        super.paintComponent(g);
        //båda problemen ligger här, den går igenom hela listan när den ändrar
        g.setColor(brushColor);
        for (Point p : points) g.fillOval(p.x, p.y, brushSize[0], brushSize[1]);
    }

    private void addPoint (Point p) {
        points.add(p);
        latestPoints.addLast(p);
        repaint();
    }

    public void sendPoint (Point p) {
        program.sendDatagram(p);
    }

    //kanske att man behöver json här för att kolla om man ska lägga till en point eller om man ska radera
    //kan koda då på ta bort alla, ta bort senaste, lägga till
    public void recievePoint (Point p) {
        javax.swing.SwingUtilities.invokeLater(() -> addPoint(p));
    }

    public void deleteAllPoints () {
        points.clear();
        latestPoints.clear();
        repaint();
    }

    public void setBrushColor (Color color) {
        brushColor = color;
    }

    public void setBrushSize (int size) {
        brushSize[0] = size;
        brushSize[1] = size;
    }

    //TODO kanske borde skicka i chatten när detta sker, (när alla sorters delete sker)
    //tar bort tio punkter i ordning med linkedlist
    public void deleteTenPoints () {
        if (!latestPoints.isEmpty()) {
            ArrayList<Point> temp = new ArrayList<>();

            if (latestPoints.size() > 10) {
                for (int i = 0; i < 10; i++) {
                    Point p = latestPoints.getLast();
                    temp.add(p);
                    latestPoints.remove(p);
                }

                points.removeAll(temp);
                latestPoints.removeAll(temp);
            } else {
                deleteAllPoints();
            }
            
            repaint();
        } else {
            return;
        }
    }
}