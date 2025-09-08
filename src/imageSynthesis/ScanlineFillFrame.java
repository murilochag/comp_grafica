package imageSynthesis;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class ScanlineFillFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private List<Point> points = new ArrayList<>();

    public ScanlineFillFrame() {
        setTitle("Preenchimento por Varredura");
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
                points.add(new Point(userX, userY));
                redrawPolygon();
            }
        });

        JPanel rightPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton fillButton = new JButton("Preencher");
        fillButton.addActionListener(new FillListener());
        rightPanel.add(fillButton);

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

    private void redrawPolygon() {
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

    private class FillListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (points.size() < 3) {
                JOptionPane.showMessageDialog(null, "Adicione pelo menos 3 pontos para formar um polígono.");
                return;
            }

            redrawPolygon();
            scanlineFill();
            gridPanel.repaint();
        }
    }

    private void scanlineFill() {
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (Point p : points) {
            minY = Math.min(minY, p.y);
            maxY = Math.max(maxY, p.y);
        }

        for (int y = minY; y <= maxY; y++) {
            List<Integer> inters = new ArrayList<>();
            for (int i = 0; i < points.size(); i++) {
                Point p1 = points.get(i);
                Point p2 = points.get((i + 1) % points.size());
                if (p1.y > p2.y) {
                    Point temp = p1;
                    p1 = p2;
                    p2 = temp;
                }
                if (y >= p1.y && y < p2.y) {
                    double dx = p2.x - p1.x;
                    double dy = p2.y - p1.y;
                    double xinter = p1.x + (y - p1.y) * dx / dy;
                    inters.add((int) Math.round(xinter));
                }
            }
            Collections.sort(inters);
            for (int j = 0; j < inters.size(); j += 2) {
                if (j + 1 < inters.size()) {
                    int xstart = inters.get(j);
                    int xend = inters.get(j + 1);
                    for (int x = xstart; x <= xend; x++) {
                        gridPanel.plot(x, y);
                    }
                }
            }
        }
    }
}
