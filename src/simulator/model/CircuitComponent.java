package simulator.model;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public abstract class CircuitComponent {
    private static int idCounter = 0;

    protected final int id;
    protected int posX, posY;
    protected List<Node> inputNodes  = new ArrayList<>();
    protected List<Node> outputNodes = new ArrayList<>();
    public static int nodeCounter = 1;

    public CircuitComponent(int posX, int posY) {
        this.id   = ++idCounter;
        this.posX = posX;
        this.posY = posY;
    }

    public static void resetCounters(){
        idCounter   = 0;
        nodeCounter = 1;
    }

    public int getId()   { return id; }
    public int getPosX() { return posX; }
    public int getPosY() { return posY; }

    public void setPos(int x, int y){ posX = x; posY = y; updateNodePositions(); }

    public List<Node> getInputNodes()  { return inputNodes; }
    public List<Node> getOutputNodes() { return outputNodes; }

    public List<Node> getAllNodes(){
        List<Node> all = new ArrayList<>(inputNodes);
        all.addAll(outputNodes);
        return all;
    }

    public Node getNodeByNumber(int num){
        for(Node n : getAllNodes()) if(n.getNumber()==num) return n;
        return null;
    }

    public abstract void evaluate();
    public abstract void draw(Graphics2D g);
    public abstract void updateNodePositions();
    public abstract String getType();

    public static final int W = 80;
    public static final int H = 50;

    protected void drawNode(Graphics2D g, Node n){
        int x = n.getPosX(), y = n.getPosY();
        g.setColor(n.getValue() ? new Color(255,80,0) : new Color(50,130,255));
        g.fillOval(x-5, y-5, 10, 10);
        g.setColor(Color.BLACK);
        g.drawOval(x-5, y-5, 10, 10);
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        FontMetrics fm = g.getFontMetrics();
        String label = String.valueOf(n.getNumber());
        g.setColor(Color.WHITE);
        g.drawString(label, x - fm.stringWidth(label)/2, y + fm.getAscent()/2 - 1);
    }
}
