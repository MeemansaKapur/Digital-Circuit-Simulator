package simulator.gui;

import simulator.model.*;
import simulator.persistence.FileManager;
import simulator.service.Simulator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

public class CircuitSimulator extends JFrame {

    private final Circuit       circuit;
    private final Simulator     simulator;
    private final CircuitCanvas canvas;
    private final JLabel        statusLabel;
    private final JLabel        shortCircuitLabel;
    private String              currentFile = null;

    private final ButtonGroup toolGroup = new ButtonGroup();

    public CircuitSimulator(){
        super("Digital Circuit Simulator v1.0");
        circuit   = new Circuit("Untitled");
        simulator = new Simulator(circuit);
        canvas    = new CircuitCanvas(circuit, simulator);
        canvas.setStatusCallback(this::setStatus);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setJMenuBar(buildMenuBar());
        add(buildToolbar(), BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(canvas);
        scroll.setBorder(BorderFactory.createLoweredBevelBorder());
        add(scroll, BorderLayout.CENTER);

      
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new CompoundBorder(
                new MatteBorder(1,0,0,0, new Color(180,190,210)),
                new EmptyBorder(4,10,4,10)));
        statusBar.setBackground(new Color(240,244,252));

        statusLabel = new JLabel("Ready — Select a tool from the toolbar");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        shortCircuitLabel = new JLabel("");
        shortCircuitLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        shortCircuitLabel.setForeground(new Color(200,30,0));

        statusBar.add(statusLabel,       BorderLayout.WEST);
        statusBar.add(shortCircuitLabel, BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);

        setupKeyBindings();
        setSize(1300, 820);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JMenuBar buildMenuBar(){
        JMenuBar mb = new JMenuBar();
        mb.setBackground(new Color(248,250,255));

        JMenu file = new JMenu("File");
        file.setMnemonic('F');
        addMenuItem(file, "New",    KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), e->newCircuit());
        addMenuItem(file, "Save",   KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), e->save());
        addMenuItem(file, "Load",   KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK), e->load());
        file.addSeparator();
        addMenuItem(file, "Exit",   null, e->System.exit(0));
        mb.add(file);

        JMenu edit = new JMenu("Edit");
        addMenuItem(edit, "Delete Selected", KeyStroke.getKeyStroke(KeyEvent.VK_DELETE,0), e->canvas.deleteSelected());
        mb.add(edit);

        JMenu simulate = new JMenu("Simulate");
        addMenuItem(simulate, "Run / Refresh",      KeyStroke.getKeyStroke(KeyEvent.VK_F5,0),                        e->runSimulation());
        addMenuItem(simulate, "Check Short Circuit", null,                                                             e->checkShortCircuit());
        addMenuItem(simulate, "Truth Table",         KeyStroke.getKeyStroke(KeyEvent.VK_T,InputEvent.CTRL_DOWN_MASK), e->showTruthTable());
        mb.add(simulate);

        JMenu help = new JMenu("Help");
        addMenuItem(help, "How to use", null, e->showHelp());
        mb.add(help);

        return mb;
    }

    private void addMenuItem(JMenu menu, String text, KeyStroke ks, ActionListener al){
        JMenuItem item = new JMenuItem(text);
        if(ks != null) item.setAccelerator(ks);
        item.addActionListener(al);
        menu.add(item);
    }


    private JPanel buildToolbar(){
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 4));
        bar.setBackground(new Color(235,240,255));
        bar.setBorder(new CompoundBorder(
                new MatteBorder(0,0,1,0, new Color(180,195,225)),
                new EmptyBorder(2,4,2,4)));

        bar.add(sectionLabel("Tools:"));
        bar.add(toolBtn("SELECT",  "\u2196 Select", CircuitCanvas.Tool.SELECT,     "Select / move / toggle switches (Esc)"));
        bar.add(toolBtn("WIRE",    "~ Wire",        CircuitCanvas.Tool.WIRE,       "Draw wire between nodes (W)"));
        bar.add(new JSeparator(SwingConstants.VERTICAL));

        bar.add(sectionLabel("Gates:"));
        bar.add(toolBtn("AND", "AND", CircuitCanvas.Tool.ADD_AND, "Add AND gate"));
        bar.add(toolBtn("OR",  "OR",  CircuitCanvas.Tool.ADD_OR,  "Add OR gate"));
        bar.add(toolBtn("NOT", "NOT", CircuitCanvas.Tool.ADD_NOT, "Add NOT gate"));
        bar.add(toolBtn("XOR", "XOR", CircuitCanvas.Tool.ADD_XOR, "Add XOR gate"));
        bar.add(new JSeparator(SwingConstants.VERTICAL));

        bar.add(sectionLabel("I/O:"));
        bar.add(toolBtn("SW",  "SW",  CircuitCanvas.Tool.ADD_SWITCH, "Add Switch input"));
        bar.add(toolBtn("LED", "LED", CircuitCanvas.Tool.ADD_LED,    "Add LED output"));
        bar.add(new JSeparator(SwingConstants.VERTICAL));

        bar.add(sectionLabel("Actions:"));
        bar.add(actionBtn("Run",     new Color(40,160,40),   e->runSimulation()));
        bar.add(actionBtn("Short?",  new Color(200,80,0),    e->checkShortCircuit()));
        bar.add(actionBtn("Table",   new Color(40,80,200),   e->showTruthTable()));
        bar.add(actionBtn("Save",    new Color(60,120,200),  e->save()));
        bar.add(actionBtn("Load",    new Color(100,60,200),  e->load()));
        bar.add(actionBtn("Delete",  new Color(180,30,30),   e->canvas.deleteSelected()));
        bar.add(actionBtn("New",     new Color(80,80,80),    e->newCircuit()));

        return bar;
    }

    private JLabel sectionLabel(String text){
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(new Color(90,100,140));
        return l;
    }

    private JToggleButton toolBtn(String name, String label, CircuitCanvas.Tool tool, String tip){
        JToggleButton btn = new JToggleButton(label);
        btn.setFont(new Font("Monospaced", Font.BOLD, 11));
        btn.setToolTipText(tip);
        // Longer labels need their natural width; keep the rest compact so the toolbar fits on one row.
        int width = label.length() > 3 ? Math.max(64, btn.getPreferredSize().width) : 64;
        btn.setPreferredSize(new Dimension(width, 30));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(220,228,248));
        btn.setForeground(new Color(30,50,120));
        toolGroup.add(btn);
        btn.addActionListener(e->{ canvas.setTool(tool); setStatus("Tool: " + name); });
        if(tool == CircuitCanvas.Tool.SELECT) btn.setSelected(true);
        return btn;
    }

    private JButton actionBtn(String label, Color fg, ActionListener al){
        JButton btn = new JButton(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setForeground(fg);
        btn.setPreferredSize(new Dimension(70, 30));
        btn.setFocusPainted(false);
        btn.addActionListener(al);
        return btn;
    }


    private void setupKeyBindings(){
        JComponent rp = getRootPane();
        rp.registerKeyboardAction(e->canvas.setTool(CircuitCanvas.Tool.SELECT),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        rp.registerKeyboardAction(e->canvas.setTool(CircuitCanvas.Tool.WIRE),
                KeyStroke.getKeyStroke('w'), JComponent.WHEN_IN_FOCUSED_WINDOW);
        rp.registerKeyboardAction(e->canvas.deleteSelected(),
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE,0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }


    private void newCircuit(){
        int ok = JOptionPane.showConfirmDialog(this,
                "Start a new circuit? Unsaved changes will be lost.",
                "New Circuit", JOptionPane.YES_NO_OPTION);
        if(ok == JOptionPane.YES_OPTION){
            circuit.clear();
            currentFile = null;
            setTitle("Digital Circuit Simulator v1.0");
            setStatus("New circuit created");
            canvas.refresh();
        }
    }

    private void save(){
        if(currentFile == null){
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Save Circuit");
            fc.setSelectedFile(new File(circuit.getName() + ".dcs"));
            if(fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            currentFile = fc.getSelectedFile().getAbsolutePath();
            if(!currentFile.endsWith(".dcs")) currentFile += ".dcs";
        }
        try{
            FileManager.save(circuit, currentFile);
            setTitle("Digital Circuit Simulator \u2014 " + currentFile);
            setStatus("Saved to " + currentFile);
        } catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Save failed: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void load(){
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Load Circuit");
        if(fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try{
            Circuit loaded = FileManager.load(fc.getSelectedFile().getAbsolutePath());
            circuit.getComponents().clear();
            circuit.getWires().clear();
            circuit.getComponents().addAll(loaded.getComponents());
            circuit.getWires().addAll(loaded.getWires());
            circuit.setName(loaded.getName());
            currentFile = fc.getSelectedFile().getAbsolutePath();
            setTitle("Digital Circuit Simulator \u2014 " + currentFile);
            canvas.refresh();
            setStatus("Loaded: " + currentFile);
        } catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Load failed: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void runSimulation(){
        simulator.simulate();
        canvas.repaint();
        updateShortStatus();
        setStatus("Simulation refreshed");
    }

    private void checkShortCircuit(){
        simulator.simulate();
        boolean sc = simulator.detectShortCircuit();
        updateShortStatus();
        if(sc){
            JOptionPane.showMessageDialog(this,
                    "Short circuit detected!\n\n" + simulator.getShortCircuitDescription(),
                    "Short Circuit", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "No short circuit detected. Circuit is valid.",
                    "Circuit OK", JOptionPane.INFORMATION_MESSAGE);
        }
        canvas.repaint();
    }

    private void showTruthTable(){
        simulator.simulate();
        new TruthTableDialog(this, circuit);
    }

    private void updateShortStatus(){
        shortCircuitLabel.setText(simulator.detectShortCircuit() ? "  \u26a1 SHORT CIRCUIT" : "");
    }

    private void setStatus(String msg){
        statusLabel.setText(msg);
        updateShortStatus();
    }

    private void showHelp(){
        String help =
            "=== Digital Circuit Simulator  Quick Guide ===\n\n" +
            "ADDING COMPONENTS:\n" +
            "  Select AND / OR / NOT / XOR / SW / LED from toolbar\n" +
            "  Then click anywhere on the canvas to place it\n\n" +
            "CONNECTING WITH WIRES:\n" +
            "  Select WIRE tool (or press W)\n" +
            "  Click a numbered node dot to start a wire\n" +
            "  Click another node dot to complete the wire\n" +
            "  Blue dot = output node   Orange dot = input node\n\n" +
            "INTERACTION:\n" +
            "  SELECT tool: click a switch to toggle ON/OFF\n" +
            "  Drag components to reposition them\n" +
            "  DELETE key removes the selected component\n\n" +
            "SIMULATION:\n" +
            "  Press Run or F5 to re-simulate\n" +
            "  LEDs glow orange when logic value is HIGH (1)\n" +
            "  Short? checks for short circuits\n" +
            "  Table generates the full truth table\n\n" +
            "OPEN PIN DEFAULTS:\n" +
            "  Unconnected switch output  ->  HIGH (1 / VCC)\n" +
            "  Unconnected LED input      ->  LOW  (0 / GND)\n\n" +
            "FILE:\n" +
            "  Ctrl+S to save   |   Ctrl+O to load\n" +
            "  Saves as .dcs (JSON format)";

        JTextArea ta = new JTextArea(help);
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setBackground(new Color(248,250,255));
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(500, 420));
        JOptionPane.showMessageDialog(this, sp, "Help", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args){
        try{ UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch(Exception ignored){}
        SwingUtilities.invokeLater(CircuitSimulator::new);
    }
}
