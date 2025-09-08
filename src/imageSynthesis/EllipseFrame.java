package imageSynthesis;

import java.awt.Dimension;
import java.awt.GridLayout;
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

public class EllipseFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private JTextField cxField, cyField, rxField, ryField;

    public EllipseFrame() {
        setTitle("Elipse - Algoritmo de Ponto Médio");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        gridPanel = new PixelGridPanel();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setPreferredSize(new Dimension(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20, PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20));
        splitPane.setLeftComponent(scrollPane);

        JPanel rightPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        rightPanel.add(new JLabel("Centro X:"));
        cxField = new JTextField("0");
        rightPanel.add(cxField);

        rightPanel.add(new JLabel("Centro Y:"));
        cyField = new JTextField("0");
        rightPanel.add(cyField);

        rightPanel.add(new JLabel("Semi-eixo X (rx):"));
        rxField = new JTextField("10");
        rightPanel.add(rxField);

        rightPanel.add(new JLabel("Semi-eixo Y (ry):"));
        ryField = new JTextField("5");
        rightPanel.add(ryField);

        JButton drawButton = new JButton("Desenhar");
        drawButton.addActionListener(new DrawEllipseListener());
        rightPanel.add(drawButton);

        JButton clearButton = new JButton("Limpar");
        clearButton.addActionListener(e -> gridPanel.clear());
        rightPanel.add(clearButton);

        splitPane.setRightComponent(rightPanel);
        splitPane.setDividerLocation(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20);
        add(splitPane);

        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private class DrawEllipseListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int cx = Integer.parseInt(cxField.getText());
                int cy = Integer.parseInt(cyField.getText());
                int rx = Integer.parseInt(rxField.getText());
                int ry = Integer.parseInt(ryField.getText());

                if (Math.abs(cx) > 22 || Math.abs(cy) > 22 || rx > 22 || ry > 22 || rx < 0 || ry < 0) {
                    JOptionPane.showMessageDialog(null, "Coordenadas do centro entre -22 e 22, semi-eixos positivos <= 22.");
                    return;
                }

                gridPanel.clear();
                midpointEllipse(cx, cy, rx, ry);
                gridPanel.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores inteiros válidos.");
            }
        }

        private void midpointEllipse(int cx, int cy, int rx, int ry) {
            int x = 0;
            int y = ry;
            int rx2 = rx * rx;
            int ry2 = ry * ry;
            int twoRx2 = 2 * rx2;
            int twoRy2 = 2 * ry2;
            int p = (int) (ry2 - (rx2 * ry) + (0.25 * rx2));

            plotEllipsePoints(cx, cy, x, y);

            while (twoRy2 * x < twoRx2 * y) {
                x++;
                if (p < 0) {
                    p += twoRy2 * x + ry2;
                } else {
                    y--;
                    p += twoRy2 * x - twoRx2 * y + ry2;
                }
                plotEllipsePoints(cx, cy, x, y);
            }

            p = (int) (ry2 * (x + 0.5) * (x + 0.5) + rx2 * (y - 1) * (y - 1) - rx2 * ry2);

            while (y > 0) {
                y--;
                if (p > 0) {
                    p += rx2 - twoRx2 * y;
                } else {
                    x++;
                    p += twoRy2 * x - twoRx2 * y + rx2;
                }
                plotEllipsePoints(cx, cy, x, y);
            }
        }

        private void plotEllipsePoints(int cx, int cy, int x, int y) {
            gridPanel.plot(cx + x, cy + y);
            gridPanel.plot(cx - x, cy + y);
            gridPanel.plot(cx + x, cy - y);
            gridPanel.plot(cx - x, cy - y);
        }
    }
}
