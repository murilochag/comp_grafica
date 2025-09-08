package imageSynthesis;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

class PolylineFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private List<Point> points = new ArrayList<>();
    private JTextField xField, yField;

    public PolylineFrame() {
        setTitle("Polilinha");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        gridPanel = new PixelGridPanel();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setPreferredSize(new Dimension(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20, PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20));
        splitPane.setLeftComponent(scrollPane);

        gridPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int gridX = e.getX() / PixelGridPanel.CELL_SIZE;
                int row = e.getY() / PixelGridPanel.CELL_SIZE;
                int gridY = PixelGridPanel.GRID_SIZE - 1 - row;
                int userX = gridX - (PixelGridPanel.GRID_SIZE / 2);
                int userY = gridY - (PixelGridPanel.GRID_SIZE / 2);
                if (Math.abs(userX) <= 22 && Math.abs(userY) <= 22) {
                    points.add(new Point(userX, userY));
                    redrawPolyline();
                } else {
                    JOptionPane.showMessageDialog(null, "Coordenadas devem estar entre -22 e 22.");
                }
            }
        });

        JPanel rightPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        rightPanel.add(new JLabel("X:"));
        xField = new JTextField(5);
        rightPanel.add(xField);

        rightPanel.add(new JLabel("Y:"));
        yField = new JTextField(5);
        rightPanel.add(yField);

        JButton addPointButton = new JButton("Adicionar Ponto");
        addPointButton.addActionListener(new AddPointListener());
        rightPanel.add(addPointButton);

        JButton clearButton = new JButton("Limpar");
        clearButton.addActionListener(e -> {
            points.clear();
            gridPanel.clear();
        });
        rightPanel.add(clearButton);

        splitPane.setRightComponent(rightPanel);
        splitPane.setDividerLocation(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20);
        add(splitPane);

        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private void redrawPolyline() {
        gridPanel.clear();
        if (points.size() < 2) return;
        for (int i = 0; i < points.size() - 1; i++) {
            drawLine(points.get(i).x, points.get(i).y, points.get(i + 1).x, points.get(i + 1).y);
        }
        if (points.size() > 2) {
            drawLine(points.get(points.size() - 1).x, points.get(points.size() - 1).y, points.get(0).x, points.get(0).y);
        }
        gridPanel.repaint();
    }

    private void drawLine(int x1, int y1, int x2, int y2) {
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

    private class AddPointListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int x = Integer.parseInt(xField.getText());
                int y = Integer.parseInt(yField.getText());

                if (Math.abs(x) > 22 || Math.abs(y) > 22) {
                    JOptionPane.showMessageDialog(null, "Coordenadas devem estar entre -22 e 22.");
                    return;
                }

                points.add(new Point(x, y));
                redrawPolyline();
                xField.setText("");
                yField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores inteiros válidos para X e Y.");
            }
        }
    }
}
