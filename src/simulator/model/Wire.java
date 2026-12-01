package simulator.model;

public class Wire {
    private static int counter = 0;
    private final int id;
    private final int fromNodeNum;
    private final int toNodeNum;
    private boolean valid;

    public Wire(int fromNodeNum, int toNodeNum) {
        this.id = ++counter;
        this.fromNodeNum = fromNodeNum;
        this.toNodeNum   = toNodeNum;
        this.valid = true;
    }

    public static void resetCounter(){ counter = 0; }

    public int getId()         { return id; }
    public int getFromNodeNum(){ return fromNodeNum; }
    public int getToNodeNum()  { return toNodeNum; }
    public boolean isValid()   { return valid; }
    public void setValid(boolean v){ valid = v; }

    @Override
    public String toString(){ return fromNodeNum + " -> " + toNodeNum; }
}
