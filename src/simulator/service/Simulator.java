package simulator.service;

import simulator.model.*;
import java.util.*;

public class Simulator {
    private final Circuit circuit;

    public Simulator(Circuit circuit){ this.circuit = circuit; }

    public void simulate(){
        for(CircuitComponent c : circuit.getComponents())
            if(c instanceof Switch) c.evaluate();

        for(int pass = 0; pass < circuit.getComponents().size() + 2; pass++){
            propagateWires();
            evaluateGates();
        }

        for(CircuitComponent c : circuit.getComponents())
            if(c instanceof LED) c.evaluate();
    }

    private void propagateWires(){
        for(Wire w : circuit.getWires()){
            Node from = circuit.findNodeByNumber(w.getFromNodeNum());
            Node to   = circuit.findNodeByNumber(w.getToNodeNum());
            if(from != null && to != null) to.setValue(from.getValue());
        }
    }

    private void evaluateGates(){
        for(CircuitComponent c : circuit.getComponents())
            if(c instanceof LogicGate) c.evaluate();
    }

    public void reset(){
        for(CircuitComponent c : circuit.getComponents()){
            for(Node n : c.getAllNodes()) n.setValue(false);
            if(c instanceof Switch) ((Switch)c).setOn(false);
        }
    }

    public boolean detectShortCircuit(){
        List<Integer> outputNums = circuit.getOutputNodeNums();

        for(Wire w : circuit.getWires()){
            boolean fromIsOut = outputNums.contains(w.getFromNodeNum());
            boolean toIsOut   = outputNums.contains(w.getToNodeNum());
            if(fromIsOut && toIsOut){
                Node f = circuit.findNodeByNumber(w.getFromNodeNum());
                Node t = circuit.findNodeByNumber(w.getToNodeNum());
                if(f != null && t != null && f.getValue() != t.getValue()) return true;
            }
        }

        Map<Integer, Boolean> inputDrivers = new HashMap<>();
        for(Wire w : circuit.getWires()){
            Node from = circuit.findNodeByNumber(w.getFromNodeNum());
            Node to   = circuit.findNodeByNumber(w.getToNodeNum());
            if(from == null || to == null) continue;
            if(to.getType() == Node.NodeType.INPUT){
                if(inputDrivers.containsKey(w.getToNodeNum())){
                    if(inputDrivers.get(w.getToNodeNum()) != from.getValue()) return true;
                } else {
                    inputDrivers.put(w.getToNodeNum(), from.getValue());
                }
            }
        }
        return false;
    }

    public String getShortCircuitDescription(){
        List<Integer> outputNums = circuit.getOutputNodeNums();
        for(Wire w : circuit.getWires()){
            boolean fromIsOut = outputNums.contains(w.getFromNodeNum());
            boolean toIsOut   = outputNums.contains(w.getToNodeNum());
            if(fromIsOut && toIsOut){
                Node f = circuit.findNodeByNumber(w.getFromNodeNum());
                Node t = circuit.findNodeByNumber(w.getToNodeNum());
                if(f != null && t != null && f.getValue() != t.getValue())
                    return "Wire " + w + " directly connects two outputs with conflicting values!";
            }
        }
        return "Multiple drivers are forcing an input to conflicting values!";
    }
}
