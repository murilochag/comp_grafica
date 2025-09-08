package imageSynthesis;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;

class CircleFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private JTextField cxField, cyField, radiusField;

    public CircleFrame() {
        setTitle("Bresenham - Círculo");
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

        // Linha 1 - Centro X
        gbc.gridx = 0; gbc.gridy = 0;
        rightPanel.add(new JLabel("Centro X:"), gbc);
        gbc.gridx = 1;
        cxField = new JTextField(5);
        rightPanel.add(cxField, gbc);

        // Linha 2 - Centro Y
        gbc.gridx = 0; gbc.gridy = 1;
        rightPanel.add(new JLabel("Centro Y:"), gbc);
        gbc.gridx = 1;
        cyField = new JTextField(5);
        rightPanel.add(cyField, gbc);

        // Linha 3 - Raio
        gbc.gridx = 0; gbc.gridy = 2;
        rightPanel.add(new JLabel("Raio:"), gbc);
        gbc.gridx = 1;
        radiusField = new JTextField(5);
        rightPanel.add(radiusField, gbc);

        // Linha 4 - Botões
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2; // ocupar 2 colunas
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        
        JButton drawButton = new JButton("Desenhar");
        drawButton.addActionListener(new DrawCircleListener());
        buttonPanel.add(drawButton);

        JButton clearButton = new JButton("Limpar");
        clearButton.addActionListener(e -> gridPanel.clear());
        buttonPanel.add(clearButton);

        rightPanel.add(buttonPanel, gbc);

        splitPane.setRightComponent(rightPanel);
        splitPane.setDividerLocation(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20);
        add(splitPane);

        pack();
        setLocationRelativeTo(null);
    }


    private class DrawCircleListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int cx = Integer.parseInt(cxField.getText());
                int cy = Integer.parseInt(cyField.getText());
                int r = Integer.parseInt(radiusField.getText());

                if (Math.abs(cx) > 22 || Math.abs(cy) > 22 || r > 22 || r < 0) {
                    JOptionPane.showMessageDialog(null, "Coordenadas do centro entre -22 e 22, raio positivo <= 22.");
                    return;
                }

                gridPanel.clear();
                bresenhamCircle(cx, cy, r);
                gridPanel.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores inteiros válidos.");
            }
        }

        private void bresenhamCircle(int cx, int cy, int r) {
            int x = 0;
            int y = r;
            int d = 3 - 2 * r;
            plotCirclePoints(cx, cy, x, y);

            while (y >= x) {
                x++;
                if (d > 0) {
                    y--;
                    d = d + 4 * (x - y) + 10;
                } else {
                    d = d + 4 * x + 6;
                }
                plotCirclePoints(cx, cy, x, y);
            }
        }

        private void plotCirclePoints(int cx, int cy, int x, int y) {
            gridPanel.plot(cx + x, cy + y);
            gridPanel.plot(cx - x, cy + y);
            gridPanel.plot(cx + x, cy - y);
            gridPanel.plot(cx - x, cy - y);
            gridPanel.plot(cx + y, cy + x);
            gridPanel.plot(cx - y, cy + x);
            gridPanel.plot(cx + y, cy - x);
            gridPanel.plot(cx - y, cy - x);
        }
    }
}
