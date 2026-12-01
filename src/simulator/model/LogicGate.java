package simulator.model;

import java.awt.*;
import java.awt.geom.*;

public class LogicGate extends CircuitComponent {
    private final GateType gateType;
    private final int numInputs;

    public LogicGate(GateType gateType, int posX, int posY) {
        super(posX, posY);
        this.gateType  = gateType;
        this.numInputs = (gateType == GateType.NOT) ? 1 : 2;

       
        for(int i = 0; i < numInputs; i++){
            inputNodes.add(new Node(nodeCounter++, Node.NodeType.INPUT, posX, posY));
        }
     
        outputNodes.add(new Node(nodeCounter++, Node.NodeType.OUTPUT, posX + W, posY + H/2));
        updateNodePositions();
    }

    @Override
    public void updateNodePositions(){
        int cx = posX, cy = posY;
        if(numInputs == 1){
            inputNodes.get(0).setPosX(cx);
            inputNodes.get(0).setPosY(cy + H/2);
        } else {
            inputNodes.get(0).setPosX(cx);
            inputNodes.get(0).setPosY(cy + H/4);
            inputNodes.get(1).setPosX(cx);
            inputNodes.get(1).setPosY(cy + 3*H/4);
        }
        outputNodes.get(0).setPosX(cx + W);
        outputNodes.get(0).setPosY(cy + H/2);
    }

    @Override
    public void evaluate(){
        boolean a = inputNodes.get(0).getValue();
        boolean result;
        switch(gateType){
            case AND: result = a && inputNodes.get(1).getValue(); break;
            case OR:  result = a || inputNodes.get(1).getValue(); break;
            case XOR: result = a ^  inputNodes.get(1).getValue(); break;
            case NOT: result = !a; break;
            default:  result = false;
        }
        outputNodes.get(0).setValue(result);
    }

    @Override
    public void draw(Graphics2D g2){
        int x = posX, y = posY;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color bodyColor = new Color(220, 235, 255);
        Color borderColor = new Color(60, 100, 180);

        switch(gateType){
            case AND: drawAND(g2, x, y, bodyColor, borderColor); break;
            case OR:  drawOR (g2, x, y, bodyColor, borderColor); break;
            case NOT: drawNOT(g2, x, y, bodyColor, borderColor); break;
            case XOR: drawXOR(g2, x, y, bodyColor, borderColor); break;
        }

        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(2));
        for(Node n : inputNodes){
            g2.drawLine(n.getPosX(), n.getPosY(), x+12, n.getPosY());
        }
      
        Node out = outputNodes.get(0);
        g2.drawLine(x + W - 12, out.getPosY(), out.getPosX(), out.getPosY());

       
        g2.setColor(new Color(30,30,120));
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        String lbl = gateType.name();
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(lbl, x + W/2 - fm.stringWidth(lbl)/2, y - 4);

       
        g2.setStroke(new BasicStroke(1));
        for(Node n : getAllNodes()) drawNode(g2, n);
    }

    private void drawAND(Graphics2D g, int x, int y, Color fill, Color border){
        Path2D path = new Path2D.Double();
        path.moveTo(x+12, y+5);
        path.lineTo(x+45, y+5);
        path.curveTo(x+68, y+5, x+68, y+H-5, x+45, y+H-5);
        path.lineTo(x+12, y+H-5);
        path.closePath();
        g.setColor(fill); g.fill(path);
        g.setColor(border); g.setStroke(new BasicStroke(2)); g.draw(path);
    }

    private void drawOR(Graphics2D g, int x, int y, Color fill, Color border){
        Path2D path = new Path2D.Double();
        path.moveTo(x+12, y+5);
        path.curveTo(x+30, y+5, x+55, y+5, x+68, y+H/2);
        path.curveTo(x+55, y+H-5, x+30, y+H-5, x+12, y+H-5);
        path.curveTo(x+22, y+H/2, x+22, y+H/2, x+12, y+5);
        path.closePath();
        g.setColor(fill); g.fill(path);
        g.setColor(border); g.setStroke(new BasicStroke(2)); g.draw(path);
    }

    private void drawNOT(Graphics2D g, int x, int y, Color fill, Color border){
        int[] xs = {x+12, x+12, x+62};
        int[] ys = {y+5,  y+H-5, y+H/2};
        g.setColor(fill); g.fillPolygon(xs, ys, 3);
        g.setColor(border); g.setStroke(new BasicStroke(2)); g.drawPolygon(xs, ys, 3);
        
        g.setColor(fill); g.fillOval(x+62, y+H/2-4, 8, 8);
        g.setColor(border); g.drawOval(x+62, y+H/2-4, 8, 8);
    }

    private void drawXOR(Graphics2D g, int x, int y, Color fill, Color border){
       
        Path2D path = new Path2D.Double();
        path.moveTo(x+16, y+5);
        path.curveTo(x+34, y+5, x+59, y+5, x+68, y+H/2);
        path.curveTo(x+59, y+H-5, x+34, y+H-5, x+16, y+H-5);
        path.curveTo(x+26, y+H/2, x+26, y+H/2, x+16, y+5);
        path.closePath();
        g.setColor(fill); g.fill(path);
        g.setColor(border); g.setStroke(new BasicStroke(2)); g.draw(path);
       
        Path2D extra = new Path2D.Double();
        extra.moveTo(x+10, y+5);
        extra.curveTo(x+20, y+H/2, x+20, y+H/2, x+10, y+H-5);
        g.draw(extra);
    }

    public GateType getGateType(){ return gateType; }
    @Override public String getType(){ return "GATE_" + gateType.name(); }
}
