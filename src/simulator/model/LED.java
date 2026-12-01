package simulator.model;

import java.awt.*;

public class LED extends CircuitComponent {
    private boolean isLit;
    private Color onColor = new Color(255, 60, 0);

    public LED(int posX, int posY){
        super(posX, posY);
        this.isLit = false;
     
        inputNodes.add(new Node(nodeCounter++, Node.NodeType.INPUT, posX, posY + H/2));
        updateNodePositions();
    }

    public boolean isLit(){ return isLit; }
    public void setLit(boolean v){ isLit = v; }

    @Override
    public void evaluate(){
     
        isLit = inputNodes.get(0).getValue();
    }

    @Override
    public void updateNodePositions(){
        inputNodes.get(0).setPosX(posX);
        inputNodes.get(0).setPosY(posY + H/2);
    }

    @Override
    public void draw(Graphics2D g2){
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int x = posX, y = posY;
        int cx = x + W/2, cy = y + H/2;
        int r = 18;

      
        if(isLit){
            for(int i = 4; i > 0; i--){
                g2.setColor(new Color(255, 80, 0, 40));
                g2.fillOval(cx-r-i*4, cy-r-i*4, (r+i*4)*2, (r+i*4)*2);
            }
        }

    
        Color fill = isLit ? onColor : new Color(80,80,80);
        g2.setColor(fill);
        g2.fillOval(cx-r, cy-r, r*2, r*2);
        g2.setColor(isLit ? new Color(200,30,0) : new Color(50,50,50));
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(cx-r, cy-r, r*2, r*2);

        
        if(isLit){
            g2.setColor(new Color(255,255,200,140));
            g2.fillOval(cx-r+4, cy-r+4, r-4, r-4);
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.setColor(isLit ? new Color(180,30,0) : Color.DARK_GRAY);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("LED", cx-fm.stringWidth("LED")/2, y-4);
        g2.drawString(isLit?"ON":"OFF", cx-fm.stringWidth(isLit?"ON":"OFF")/2, y+H+12);

        g2.setColor(Color.DARK_GRAY);
        g2.setStroke(new BasicStroke(2));
        Node in = inputNodes.get(0);
        g2.drawLine(in.getPosX(), in.getPosY(), x+8, in.getPosY());

        g2.setStroke(new BasicStroke(1));
        for(Node n : getAllNodes()) drawNode(g2, n);
    }

    @Override public String getType(){ return "LED"; }
}
