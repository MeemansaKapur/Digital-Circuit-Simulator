package simulator.model;

public class Node {
    public enum NodeType { INPUT, OUTPUT }

    private int nodeNum;
    private final NodeType type;
    private int posX, posY;
    private boolean value;

    public Node(int nodeNum, NodeType type, int posX, int posY) {
        this.nodeNum = nodeNum;
        this.type = type;
        this.posX = posX;
        this.posY = posY;
        this.value = false;
    }

    public int getNumber()   { return nodeNum; }
    public NodeType getType(){ return type; }
    public int getPosX()     { return posX; }
    public int getPosY()     { return posY; }
    public boolean getValue(){ return value; }

    public void setNumber(int n){ nodeNum = n; }
    public void setPosX(int x){ posX = x; }
    public void setPosY(int y){ posY = y; }
    public void setValue(boolean v){ value = v; }

    @Override
    public String toString(){ return "N" + nodeNum; }
}
