package simulator.model;

import java.awt.*;

public class Switch extends CircuitComponent {
    private boolean isOn;

    public Switch(int posX, int posY) {
        super(posX, posY);
        this.isOn = false;
       
        outputNodes.add(new Node(nodeCounter++, Node.NodeType.OUTPUT, posX + W, posY + H/2));
        updateNodePositions();
    }

    public void toggle(){ isOn = !isOn; }
    public boolean isOn(){ return isOn; }
    public void setOn(boolean on){ isOn = on; }

    @Override
    public void evaluate(){
        
        outputNodes.get(0).setValue(isOn);
    }

    @Override
    public void updateNodePositions(){
        outputNodes.get(0).setPosX(posX + W);
        outputNodes.get(0).setPosY(posY + H/2);
    }

    @Override
    public void draw(Graphics2D g2){
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int x = posX, y = posY;

        
        Color body = isOn ? new Color(180,255,180) : new Color(255,200,200);
        Color border = isOn ? new Color(30,150,30) : new Color(180,30,30);
        g2.setColor(body);
        g2.fillRoundRect(x+4, y+4, W-8, H-8, 12, 12);
        g2.setColor(border);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x+4, y+4, W-8, H-8, 12, 12);

  
        int lx1 = x+20, ly = y+H/2;
        int lx2 = isOn ? x+W-20 : x+32;
        g2.setColor(border);
        g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(lx1, ly, lx2, ly);
        g2.setColor(Color.DARK_GRAY);
        g2.fillOval(lx2-5, ly-5, 10, 10);

      
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.setColor(border);
        String lbl = isOn ? "ON" : "OFF";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("SW", x+W/2-fm.stringWidth("SW")/2, y-4);
        g2.drawString(lbl, x+W/2-fm.stringWidth(lbl)/2, y+H+12);

       
        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(2));
        Node out = outputNodes.get(0);
        g2.drawLine(x+W-4, out.getPosY(), out.getPosX(), out.getPosY());

        g2.setStroke(new BasicStroke(1));
        for(Node n : getAllNodes()) drawNode(g2, n);
    }

    @Override public String getType(){ return "SWITCH"; }
}
