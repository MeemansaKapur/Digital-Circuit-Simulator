package simulator.service;

import simulator.model.*;
import java.util.*;

public class TruthTable {
    private final Circuit   circuit;
    private final Simulator sim;

    private List<String>    headers;
    private List<boolean[]> rows;

    public TruthTable(Circuit circuit){
        this.circuit = circuit;
        this.sim     = new Simulator(circuit);
    }

    public void generate(){
        headers = new ArrayList<>();
        rows    = new ArrayList<>();

        List<Switch> switches = new ArrayList<>();
        List<LED>    leds     = new ArrayList<>();
        for(CircuitComponent c : circuit.getComponents()){
            if(c instanceof Switch) switches.add((Switch)c);
            if(c instanceof LED)    leds.add((LED)c);
        }

        if(switches.isEmpty() || leds.isEmpty()) return;

        for(int i=0;i<switches.size();i++) headers.add("SW" +(i+1));
        for(int i=0;i<leds.size();i++)    headers.add("LED"+(i+1));

        int combos = 1 << switches.size();
        boolean[] saved = new boolean[switches.size()];
        for(int i=0;i<switches.size();i++) saved[i]=switches.get(i).isOn();

        for(int combo=0;combo<combos;combo++){
            for(int b=0;b<switches.size();b++)
                switches.get(b).setOn(((combo>>(switches.size()-1-b))&1)==1);
            sim.simulate();
            boolean[] row = new boolean[switches.size()+leds.size()];
            for(int b=0;b<switches.size();b++) row[b]=switches.get(b).isOn();
            for(int b=0;b<leds.size();b++)     row[switches.size()+b]=leds.get(b).isLit();
            rows.add(row);
        }

        for(int i=0;i<switches.size();i++) switches.get(i).setOn(saved[i]);
        sim.simulate();
    }

    public List<String>    getHeaders(){ return headers; }
    public List<boolean[]> getRows()   { return rows; }

    public Object[][] toTableData(){
        if(rows==null) return new Object[0][0];
        Object[][] data = new Object[rows.size()][headers.size()];
        for(int r=0;r<rows.size();r++)
            for(int c=0;c<headers.size();c++)
                data[r][c] = rows.get(r)[c] ? "1" : "0";
        return data;
    }
}
