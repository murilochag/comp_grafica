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

class BezierCurveFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private JTextField x0Field, y0Field, x1Field, y1Field, x2Field, y2Field;

    public BezierCurveFrame() {
        setTitle("Bézier - Curva Grau 2");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        gridPanel = new PixelGridPanel();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setPreferredSize(new Dimension(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20, PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20));
        splitPane.setLeftComponent(scrollPane);

        JPanel rightPanel = new JPanel(new GridLayout(8, 2, 10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        rightPanel.add(new JLabel("P0 X:"));
        x0Field = new JTextField(5);
        rightPanel.add(x0Field);

        rightPanel.add(new JLabel("P0 Y:"));
        y0Field = new JTextField(5);
        rightPanel.add(y0Field);

        rightPanel.add(new JLabel("P1 X:"));
        x1Field = new JTextField(5);
        rightPanel.add(x1Field);

        rightPanel.add(new JLabel("P1 Y:"));
        y1Field = new JTextField(5);
        rightPanel.add(y1Field);

        rightPanel.add(new JLabel("P2 X:"));
        x2Field = new JTextField(5);
        rightPanel.add(x2Field);

        rightPanel.add(new JLabel("P2 Y:"));
        y2Field = new JTextField(5);
        rightPanel.add(y2Field);

        JButton drawButton = new JButton("Desenhar");
        drawButton.addActionListener(new DrawBezierListener());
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

    private class DrawBezierListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int x0 = Integer.parseInt(x0Field.getText());
                int y0 = Integer.parseInt(y0Field.getText());
                int x1 = Integer.parseInt(x1Field.getText());
                int y1 = Integer.parseInt(y1Field.getText());
                int x2 = Integer.parseInt(x2Field.getText());
                int y2 = Integer.parseInt(y2Field.getText());

                if (Math.abs(x0) > 22 || Math.abs(y0) > 22 ||
                    Math.abs(x1) > 22 || Math.abs(y1) > 22 ||
                    Math.abs(x2) > 22 || Math.abs(y2) > 22) {
                    JOptionPane.showMessageDialog(null, "Coordenadas devem estar entre -22 e 22.");
                    return;
                }

                gridPanel.clear();
                drawBezierCurve(x0, y0, x1, y1, x2, y2);
                gridPanel.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores inteiros válidos.");
            }
        }

        private void drawBezierCurve(int x0, int y0, int x1, int y1, int x2, int y2) {
            // Passo 1: calcular distâncias (comprimento das cordas)
            double d0 = Math.hypot(x1 - x0, y1 - y0);
            double d1 = Math.hypot(x2 - x1, y2 - y1);

            double total = d0 + d1;

            // Passo 2: parâmetros normalizados
            double u0 = 0.0;
            double u1 = d0 / total;
            double u2 = 1.0;

            int steps = 100;
            for (int i = 0; i <= steps; i++) {
                // Passo 3: parâmetro corda (vai de 0 até 1)
                double u = (double) i / steps;

                // Reparametrização por cordas
                // Interpola entre u0 e u2 usando u
                double t = (1 - u) * u0 + u * u2;  

                // Fórmula de Bézier quadrática, mas com t ajustado
                double xt = (1 - t) * (1 - t) * x0
                          + 2 * (1 - t) * t * x1
                          + t * t * x2;

                double yt = (1 - t) * (1 - t) * y0
                          + 2 * (1 - t) * t * y1
                          + t * t * y2;

                int px = (int) Math.round(xt);
                int py = (int) Math.round(yt);
                gridPanel.plot(px, py);
            }
        }

    }
}
