package simulator.gui;

import simulator.model.Circuit;
import simulator.service.TruthTable;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.*;
import java.util.List;

public class TruthTableDialog extends JDialog {

    public TruthTableDialog(JFrame parent, Circuit circuit){
        super(parent, "Truth Table — " + circuit.getName(), true);

        TruthTable tt = new TruthTable(circuit);
        tt.generate();

        List<String> headers = tt.getHeaders();
        Object[][]   data    = tt.toTableData();

        if(headers == null || headers.isEmpty()){
            JOptionPane.showMessageDialog(parent,
                "Add at least one Switch and one LED before generating the truth table.",
                "No inputs/outputs", JOptionPane.WARNING_MESSAGE);
            dispose(); return;
        }

        String[] cols = headers.toArray(new String[0]);
        DefaultTableModel model = new DefaultTableModel(data, cols){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Monospaced", Font.PLAIN, 14));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setShowGrid(true);
        table.setGridColor(new Color(200,210,230));

        // Color rows: all-1 LED rows green, all-0 LED rows gray
        int numSwitches = 0;
        for(String h : headers) if(h.startsWith("SW")) numSwitches++;
        final int ns = numSwitches;

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col){
                super.getTableCellRendererComponent(t,val,sel,foc,row,col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if(!sel){
                    // Highlight separator between inputs and outputs
                    if(col >= ns){
                        String v = (String)val;
                        setBackground("1".equals(v) ? new Color(200,255,200) : new Color(255,220,220));
                        setForeground("1".equals(v) ? new Color(0,100,0) : new Color(150,0,0));
                    } else {
                        setBackground(row%2==0 ? Color.WHITE : new Color(245,247,252));
                        setForeground(Color.DARK_GRAY);
                    }
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(Math.max(400, cols.length*100+40),
                Math.min(500, data.length*24+60)));

        JButton exportBtn = new JButton("Export CSV");
        exportBtn.addActionListener(e -> exportCSV(parent, headers, data));

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(exportBtn);
        btnPanel.add(closeBtn);

        JLabel info = new JLabel(data.length + " combinations | " +
                ns + " input(s) | " + (cols.length - ns) + " output(s)");
        info.setFont(new Font("SansSerif", Font.ITALIC, 12));
        info.setForeground(Color.GRAY);
        info.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));

        setLayout(new BorderLayout(8,8));
        add(info,   BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
        setVisible(true);
    }

    private void exportCSV(JFrame parent, List<String> headers, Object[][] data){
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("truth_table.csv"));
        if(fc.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION){
            try(PrintWriter pw = new PrintWriter(fc.getSelectedFile())){
                pw.println(String.join(",", headers));
                for(Object[] row : data){
                    StringBuilder sb = new StringBuilder();
                    for(int i=0;i<row.length;i++){
                        if(i>0) sb.append(",");
                        sb.append(row[i]);
                    }
                    pw.println(sb);
                }
                JOptionPane.showMessageDialog(parent, "CSV exported successfully.");
            } catch(IOException ex){
                JOptionPane.showMessageDialog(parent, "Export failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
