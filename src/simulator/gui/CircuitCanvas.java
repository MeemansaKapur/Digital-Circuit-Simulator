package simulator.gui;

import simulator.model.*;
import simulator.service.Simulator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class CircuitCanvas extends JPanel {

    public enum Tool { SELECT, WIRE, ADD_AND, ADD_OR, ADD_NOT, ADD_XOR, ADD_SWITCH, ADD_LED }

    private static final int CW = CircuitComponent.W;
    private static final int CH = CircuitComponent.H;
    private static final int SNAP = 20;

    private final Circuit   circuit;
    private final Simulator simulator;
    private Tool currentTool = Tool.SELECT;

    private Integer         pendingFromNode = null;
    private CircuitComponent dragging        = null;
    private int dragOffX, dragOffY;
    private CircuitComponent selected        = null;
    private Integer          hoverNode       = null;

    private Consumer<String> statusCallback;

    public CircuitCanvas(Circuit circuit, Simulator simulator){
        this.circuit   = circuit;
        this.simulator = simulator;
        setBackground(new Color(245,248,252));
        setPreferredSize(new Dimension(1200, 800));

        MouseAdapter ma = new MouseAdapter(){
            @Override public void mousePressed(MouseEvent e) { onPress(e);   }
            @Override public void mouseReleased(MouseEvent e){ onRelease(e); }
            @Override public void mouseDragged(MouseEvent e) { onDrag(e);    }
            @Override public void mouseMoved(MouseEvent e)   { onMove(e);    }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    public void setStatusCallback(Consumer<String> cb){ statusCallback = cb; }
    public void setTool(Tool t){ currentTool = t; pendingFromNode = null; repaint(); }
    public Tool getTool(){ return currentTool; }
    public CircuitComponent getSelected(){ return selected; }


    private void onPress(MouseEvent e){
        int mx = e.getX(), my = e.getY();

        if(currentTool == Tool.SELECT){
            CircuitComponent hit = hitTest(mx, my);
            if(hit instanceof Switch && SwingUtilities.isLeftMouseButton(e)){
                ((Switch)hit).toggle();
                simulator.simulate();
                selected = hit;
                repaint();
                return;
            }
            selected = hit;
            if(hit != null){
                dragging = hit;
                dragOffX = mx - hit.getPosX();
                dragOffY = my - hit.getPosY();
            }
            repaint();
            return;
        }

        if(currentTool == Tool.WIRE){
            Integer node = pickNode(mx, my);
            if(node != null){
                if(pendingFromNode == null){
                    pendingFromNode = node;
                    status("Wire started at node " + node + " — click destination node");
                } else {
                    if(!node.equals(pendingFromNode)){
                        boolean ok = circuit.addWire(pendingFromNode, node);
                        if(ok){ simulator.simulate(); status("Wire: " + pendingFromNode + " → " + node); }
                        else    status("Wire already exists.");
                    }
                    pendingFromNode = null;
                    repaint();
                }
            }
            return;
        }

        int sx = snap(mx - CW/2);
        int sy = snap(my - CH/2);

        CircuitComponent c = null;
        switch(currentTool){
            case ADD_AND:    c = new LogicGate(GateType.AND, sx, sy); break;
            case ADD_OR:     c = new LogicGate(GateType.OR,  sx, sy); break;
            case ADD_NOT:    c = new LogicGate(GateType.NOT, sx, sy); break;
            case ADD_XOR:    c = new LogicGate(GateType.XOR, sx, sy); break;
            case ADD_SWITCH: c = new Switch(sx, sy); break;
            case ADD_LED:    c = new LED(sx, sy); break;
            default: break;
        }
        if(c != null){
            if(wouldOverlap(c.getPosX(), c.getPosY(), null)){
                Point p = findFreeSpot(c.getPosX(), c.getPosY());
                c.setPos(p.x, p.y);
            }
            circuit.addComponent(c);
            simulator.simulate();
            selected = c;
            status("Added " + c.getType() + " — nodes: " + nodeList(c));
        }
        repaint();
    }

    private void onRelease(MouseEvent e){ dragging = null; }

    private void onDrag(MouseEvent e){
        if(dragging != null && currentTool == Tool.SELECT){
            int nx = snap(e.getX() - dragOffX);
            int ny = snap(e.getY() - dragOffY);
            if(!wouldOverlap(nx, ny, dragging)){
                dragging.setPos(nx, ny);
                simulator.simulate();
                repaint();
            }
        }
    }

    private void onMove(MouseEvent e){
        Integer prev = hoverNode;
        hoverNode = pickNode(e.getX(), e.getY());
        if(!Objects.equals(prev, hoverNode)) repaint();
    }

    // ---- Painting ----

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawGrid(g2);
        drawWires(g2);
        drawComponents(g2);
        drawPendingWire(g2);
        g2.dispose();
    }

    private void drawGrid(Graphics2D g2){
        g2.setColor(new Color(220,228,240));
        g2.setStroke(new BasicStroke(0.5f));
        for(int x=0;x<getWidth();x+=SNAP)  g2.drawLine(x,0,x,getHeight());
        for(int y=0;y<getHeight();y+=SNAP) g2.drawLine(0,y,getWidth(),y);
    }

    private void drawWires(Graphics2D g2){
        for(Wire w : circuit.getWires()){
            Node from = circuit.findNodeByNumber(w.getFromNodeNum());
            Node to   = circuit.findNodeByNumber(w.getToNodeNum());
            if(from==null||to==null) continue;
            boolean active = from.getValue();
            Color wc = active ? new Color(255,100,0) : new Color(60,60,80);
            g2.setColor(wc);
            g2.setStroke(new BasicStroke(2.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            int x1=from.getPosX(),y1=from.getPosY(),x2=to.getPosX(),y2=to.getPosY();
            int midX=(x1+x2)/2;
            g2.drawLine(x1,y1,midX,y1);
            g2.drawLine(midX,y1,midX,y2);
            g2.drawLine(midX,y2,x2,y2);
            g2.setColor(wc.darker());
            g2.fillOval(x1-4,y1-4,8,8);
            g2.fillOval(x2-4,y2-4,8,8);
        }
    }

    private void drawComponents(Graphics2D g2){
        for(CircuitComponent c : circuit.getComponents()){
            if(c==selected){
                g2.setColor(new Color(100,180,255,60));
                g2.fillRoundRect(c.getPosX()-6,c.getPosY()-6,CW+12,CH+12,12,12);
                g2.setColor(new Color(60,140,240));
                g2.setStroke(new BasicStroke(2,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND,1f,new float[]{4,3},0));
                g2.drawRoundRect(c.getPosX()-6,c.getPosY()-6,CW+12,CH+12,12,12);
                g2.setStroke(new BasicStroke(1));
            }
            c.draw(g2);
        }
        if(hoverNode!=null){
            Node n=circuit.findNodeByNumber(hoverNode);
            if(n!=null){ g2.setColor(new Color(255,220,0,180)); g2.fillOval(n.getPosX()-8,n.getPosY()-8,16,16); }
        }
    }

    private void drawPendingWire(Graphics2D g2){
        if(pendingFromNode!=null){
            Node n=circuit.findNodeByNumber(pendingFromNode);
            if(n!=null){
                g2.setColor(new Color(255,180,0));
                g2.setStroke(new BasicStroke(2,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND,1f,new float[]{5,4},0));
                g2.drawOval(n.getPosX()-10,n.getPosY()-10,20,20);
            }
        }
    }

    // ---- Utilities ----

    private CircuitComponent hitTest(int mx, int my){
        List<CircuitComponent> comps = circuit.getComponents();
        for(int i=comps.size()-1;i>=0;i--){
            CircuitComponent c=comps.get(i);
            if(mx>=c.getPosX()&&mx<=c.getPosX()+CW&&my>=c.getPosY()&&my<=c.getPosY()+CH) return c;
        }
        return null;
    }

    private Integer pickNode(int mx, int my){
        for(CircuitComponent c : circuit.getComponents()){
            for(Node n : c.getAllNodes()){
                int dx=n.getPosX()-mx, dy=n.getPosY()-my;
                if(dx*dx+dy*dy<=100) return n.getNumber();
            }
        }
        return null;
    }

    private boolean wouldOverlap(int x, int y, CircuitComponent exclude){
        final int PAD=10;
        for(CircuitComponent c : circuit.getComponents()){
            if(c==exclude) continue;
            if(x<c.getPosX()+CW+PAD&&x+CW+PAD>c.getPosX()&&
               y<c.getPosY()+CH+PAD&&y+CH+PAD>c.getPosY()) return true;
        }
        return false;
    }

    private Point findFreeSpot(int sx, int sy){
        for(int dy=0;dy<10;dy++) for(int dx=0;dx<10;dx++){
            int nx=sx+dx*(CW+SNAP*2), ny=sy+dy*(CH+SNAP*2);
            if(!wouldOverlap(nx,ny,null)) return new Point(nx,ny);
        }
        return new Point(sx,sy);
    }

    private int snap(int v){ return Math.max(0,(v/SNAP)*SNAP); }

    private String nodeList(CircuitComponent c){
        List<String> nums=new ArrayList<>();
        for(Node n:c.getAllNodes()) nums.add(String.valueOf(n.getNumber()));
        return String.join(", ",nums);
    }

    private void status(String msg){ if(statusCallback!=null) statusCallback.accept(msg); }

    public void deleteSelected(){
        if(selected!=null){
            circuit.removeWiresForComponent(selected);
            circuit.removeComponent(selected);
            selected=null;
            simulator.simulate();
            repaint();
        }
    }

    /** Call after the circuit is replaced: drops references to the old circuit's parts. */
    public void refresh(){
        selected = null;
        dragging = null;
        pendingFromNode = null;
        hoverNode = null;
        simulator.simulate();
        repaint();
    }
}
