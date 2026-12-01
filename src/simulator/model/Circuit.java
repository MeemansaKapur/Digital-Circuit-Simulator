package simulator.model;

import java.util.ArrayList;
import java.util.List;

public class Circuit {
    private String name;
    private final List<CircuitComponent> components = new ArrayList<>();
    private final List<Wire>             wires      = new ArrayList<>();

    public Circuit(String name){ this.name = name; }

    public String getName(){ return name; }
    public void setName(String n){ name = n; }

    public List<CircuitComponent> getComponents(){ return components; }
    public List<Wire>             getWires()     { return wires; }

    public void addComponent(CircuitComponent c){ components.add(c); }
    public void removeComponent(CircuitComponent c){ components.remove(c); }

    public boolean addWire(int fromNum, int toNum){
        for(Wire w : wires)
            if(w.getFromNodeNum()==fromNum && w.getToNodeNum()==toNum) return false;
        wires.add(new Wire(fromNum, toNum));
        return true;
    }

    public void removeWiresForComponent(CircuitComponent c){
        List<Integer> nums = new ArrayList<>();
        for(Node n : c.getAllNodes()) nums.add(n.getNumber());
        wires.removeIf(w -> nums.contains(w.getFromNodeNum()) || nums.contains(w.getToNodeNum()));
    }

    public Node findNodeByNumber(int num){
        for(CircuitComponent c : components){
            Node n = c.getNodeByNumber(num);
            if(n != null) return n;
        }
        return null;
    }

    public CircuitComponent findComponentByNode(int nodeNum){
        for(CircuitComponent c : components)
            if(c.getNodeByNumber(nodeNum) != null) return c;
        return null;
    }

    public List<Integer> getOutputNodeNums(){
        List<Integer> out = new ArrayList<>();
        for(CircuitComponent c : components)
            for(Node n : c.getOutputNodes()) out.add(n.getNumber());
        return out;
    }

    public void clear(){
        components.clear();
        wires.clear();
        CircuitComponent.resetCounters();
        Wire.resetCounter();
    }
}
