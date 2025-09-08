package imageSynthesis;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.BiConsumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;


class BresenhamLineFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private JTextField x1Field, y1Field, x2Field, y2Field;

    public BresenhamLineFrame() {
        setTitle("Bresenham - Linha");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        gridPanel = new PixelGridPanel();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setPreferredSize(new Dimension(
                PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20,
                PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20));
        splitPane.setLeftComponent(scrollPane);

        // Painel da direita com GridBagLayout
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Método auxiliar para criar linha com Label + Field
        BiConsumer<String, JTextField> addField = (label, field) -> {
            int row = rightPanel.getComponentCount() / 2; // linha atual
            gbc.gridx = 0; gbc.gridy = row;
            rightPanel.add(new JLabel(label), gbc);
            gbc.gridx = 1;
            rightPanel.add(field, gbc);
        };

        x1Field = new JTextField(10);
        y1Field = new JTextField(10);
        x2Field = new JTextField(10);
        y2Field = new JTextField(10);

        addField.accept("X1:", x1Field);
        addField.accept("Y1:", y1Field);
        addField.accept("X2:", x2Field);
        addField.accept("Y2:", y2Field);

        // Linha de botões
        gbc.gridx = 0; gbc.gridy++;
        gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Ações"));

        JButton drawButton = new JButton("Desenhar");
        drawButton.addActionListener(new DrawLineListener());
        buttonPanel.add(drawButton);

        JButton clearButton = new JButton("Limpar");
        clearButton.addActionListener(e -> gridPanel.clear());
        buttonPanel.add(clearButton);

        rightPanel.add(buttonPanel, gbc);

        splitPane.setRightComponent(rightPanel);
        splitPane.setDividerLocation(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20);
        splitPane.setResizeWeight(1.0); // prioriza a área do grid
        add(splitPane);

        pack();
        setLocationRelativeTo(null);
    }



    private class DrawLineListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int x1 = Integer.parseInt(x1Field.getText());
                int y1 = Integer.parseInt(y1Field.getText());
                int x2 = Integer.parseInt(x2Field.getText());
                int y2 = Integer.parseInt(y2Field.getText());

                if (Math.abs(x1) > 22 || Math.abs(y1) > 22 || Math.abs(x2) > 22 || Math.abs(y2) > 22) {
                    JOptionPane.showMessageDialog(null, "Coordenadas devem estar entre -22 e 22.");
                    return;
                }

                gridPanel.clear();
                bresenhamLine(x1, y1, x2, y2);
                gridPanel.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores inteiros válidos.");
            }
        }

        private void bresenhamLine(int x1, int y1, int x2, int y2) {
            int dx = Math.abs(x2 - x1);
            int dy = Math.abs(y2 - y1);
            int sx = x1 < x2 ? 1 : -1;
            int sy = y1 < y2 ? 1 : -1;
            int err = dx - dy;

            while (true) {
                gridPanel.plot(x1, y1);
                if (x1 == x2 && y1 == y2) break;
                int e2 = 2 * err;
                if (e2 > -dy) {
                    err -= dy;
                    x1 += sx;
                }
                if (e2 < dx) {
                    err += dx;
                    y1 += sy;
                }
            }
        }
    }
}
