package simulator.persistence;

import simulator.model.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class FileManager {

    public static void save(Circuit circuit, String filePath) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"name\": \"").append(esc(circuit.getName())).append("\",\n");
        sb.append("  \"nodeCounter\": ").append(CircuitComponent.nodeCounter).append(",\n");

        sb.append("  \"components\": [\n");
        var comps = circuit.getComponents();
        for(int i=0;i<comps.size();i++){
            CircuitComponent c = comps.get(i);
            sb.append("    {");
            sb.append("\"id\":").append(c.getId()).append(",");
            sb.append("\"type\":\"").append(c.getType()).append("\",");
            sb.append("\"posX\":").append(c.getPosX()).append(",");
            sb.append("\"posY\":").append(c.getPosY());
            if(c instanceof Switch) sb.append(",\"isOn\":").append(((Switch)c).isOn());
            sb.append(",\"inputNodes\":[");
            var ins = c.getInputNodes();
            for(int j=0;j<ins.size();j++){
                sb.append(ins.get(j).getNumber());
                if(j<ins.size()-1) sb.append(",");
            }
            sb.append("],\"outputNodes\":[");
            var outs = c.getOutputNodes();
            for(int j=0;j<outs.size();j++){
                sb.append(outs.get(j).getNumber());
                if(j<outs.size()-1) sb.append(",");
            }
            sb.append("]}");
            if(i<comps.size()-1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ],\n");

        sb.append("  \"wires\": [\n");
        var wires = circuit.getWires();
        for(int i=0;i<wires.size();i++){
            Wire w = wires.get(i);
            sb.append("    {\"from\":").append(w.getFromNodeNum())
              .append(",\"to\":").append(w.getToNodeNum()).append("}");
            if(i<wires.size()-1) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ]\n}\n");

        Files.writeString(Path.of(filePath), sb.toString());
    }

    public static Circuit load(String filePath) throws IOException {
        String json = Files.readString(Path.of(filePath));
        int previousCounter = CircuitComponent.nodeCounter;
        try{
            return parse(json);
        } catch(IOException | RuntimeException ex){
            // The open circuit stays in use after a failed load, so keep its numbering intact.
            CircuitComponent.nodeCounter = previousCounter;
            throw ex;
        }
    }

    private static Circuit parse(String json) throws IOException {
        CircuitComponent.resetCounters();
        Wire.resetCounter();

        Circuit circuit = new Circuit(extractString(json, "name"));
        int nextNode = Math.max(1, extractInt(json, "nodeCounter"));

        String compsSection = extractArray(json, "components");
        for(String obj : splitObjects(compsSection)){
            String type = extractString(obj, "type");
            int posX = extractInt(obj, "posX");
            int posY = extractInt(obj, "posY");

            CircuitComponent c;
            if(type.equals("SWITCH")){
                Switch sw = new Switch(posX, posY);
                sw.setOn(extractBool(obj, "isOn"));
                c = sw;
            } else if(type.equals("LED")){
                c = new LED(posX, posY);
            } else {
                GateType gt = GateType.valueOf(type.substring(5));
                c = new LogicGate(gt, posX, posY);
            }
            // Wires refer to nodes by number, so each node must get its saved number back.
            restoreNodeNumbers(c.getInputNodes(),  extractIntArray(obj, "inputNodes"));
            restoreNodeNumbers(c.getOutputNodes(), extractIntArray(obj, "outputNodes"));
            for(Node n : c.getAllNodes()) nextNode = Math.max(nextNode, n.getNumber() + 1);
            circuit.addComponent(c);
        }
        // Creating the components advanced the counter, so set it only once they all exist.
        CircuitComponent.nodeCounter = nextNode;

        String wiresSection = extractArray(json, "wires");
        for(String obj : splitObjects(wiresSection)){
            int from = extractInt(obj, "from");
            int to   = extractInt(obj, "to");
            circuit.addWire(from, to);
        }

        return circuit;
    }

    private static void restoreNodeNumbers(List<Node> nodes, int[] saved) throws IOException {
        if(nodes.size() != saved.length)
            throw new IOException("Invalid circuit file: wrong number of nodes for a component");
        for(int i=0;i<saved.length;i++) nodes.get(i).setNumber(saved[i]);
    }

    private static String esc(String s){ return s.replace("\\","\\\\").replace("\"","\\\""); }

    private static String extractString(String json, String key){
        String pattern = "\"" + key + "\"";
        int ki = json.indexOf(pattern);
        if(ki<0) return "";
        int colon = json.indexOf(':', ki);
        int q1 = json.indexOf('"', colon+1);
        int q2 = json.indexOf('"', q1+1);
        return json.substring(q1+1, q2);
    }

    private static int extractInt(String json, String key){
        String pattern = "\"" + key + "\"";
        int ki = json.indexOf(pattern);
        if(ki<0) return 0;
        int colon = json.indexOf(':', ki);
        int start = colon+1;
        while(start<json.length() && !Character.isDigit(json.charAt(start))) start++;
        int end = start;
        while(end<json.length() && Character.isDigit(json.charAt(end))) end++;
        if(start==end) return 0;
        return Integer.parseInt(json.substring(start, end));
    }

    private static boolean extractBool(String json, String key){
        String pattern = "\"" + key + "\"";
        int ki = json.indexOf(pattern);
        if(ki<0) return false;
        int colon = json.indexOf(':', ki);
        return json.substring(colon+1).trim().startsWith("true");
    }

    private static int[] extractIntArray(String json, String key){
        String pattern = "\"" + key + "\"";
        int ki = json.indexOf(pattern);
        if(ki<0) return new int[0];
        int b1 = json.indexOf('[', ki);
        int b2 = json.indexOf(']', b1);
        String inner = json.substring(b1+1, b2).trim();
        if(inner.isEmpty()) return new int[0];
        String[] parts = inner.split(",");
        int[] res = new int[parts.length];
        for(int i=0;i<parts.length;i++) res[i]=Integer.parseInt(parts[i].trim());
        return res;
    }

    private static String extractArray(String json, String key){
        String pattern = "\"" + key + "\"";
        int ki = json.indexOf(pattern);
        if(ki<0) return "";
        int b1 = json.indexOf('[', ki);
        int depth=0, end=b1;
        for(;end<json.length();end++){
            if(json.charAt(end)=='[') depth++;
            else if(json.charAt(end)==']'){ depth--; if(depth==0) break; }
        }
        return json.substring(b1+1, end);
    }

    private static java.util.List<String> splitObjects(String inner){
        java.util.List<String> list = new java.util.ArrayList<>();
        int depth=0, start=-1;
        for(int i=0;i<inner.length();i++){
            char ch = inner.charAt(i);
            if(ch=='{'){ if(depth==0) start=i; depth++; }
            else if(ch=='}'){ depth--; if(depth==0 && start>=0){ list.add(inner.substring(start,i+1)); start=-1; } }
        }
        return list;
    }
}
