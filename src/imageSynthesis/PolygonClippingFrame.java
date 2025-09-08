package imageSynthesis;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class PolygonClippingFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private List<Point> points = new ArrayList<>();
    private JTextField xminField, yminField, xmaxField, ymaxField;
    private Point winMin, winMax;

    public PolygonClippingFrame() {
        setTitle("Recorte de Polígono - Sutherland-Hodgman");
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
                if (Math.abs(userX) > 22 || Math.abs(userY) > 22) {
                    JOptionPane.showMessageDialog(null, "Coordenadas devem estar entre -22 e 22.");
                    return;
                }

                if (e.isShiftDown()) {
                    // Modo janela (pressione Shift para adicionar pontos da janela)
                    if (winMin == null) {
                        winMin = new Point(userX, userY);
                        xminField.setText(String.valueOf(userX));
                        yminField.setText(String.valueOf(userY));
                    } else {
                        winMax = new Point(userX, userY);
                        xmaxField.setText(String.valueOf(userX));
                        ymaxField.setText(String.valueOf(userY));
                    }
                } else {
                    // Modo polígono
                    points.add(new Point(userX, userY));
                    redrawPolygon();
                }
            }
        });

        JPanel rightPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        rightPanel.add(new JLabel("Janela Xmin:"));
        xminField = new JTextField(5);
        rightPanel.add(xminField);

        rightPanel.add(new JLabel("Janela Ymin:"));
        yminField = new JTextField(5);
        rightPanel.add(yminField);

        rightPanel.add(new JLabel("Janela Xmax:"));
        xmaxField = new JTextField(5);
        rightPanel.add(xmaxField);

        rightPanel.add(new JLabel("Janela Ymax:"));
        ymaxField = new JTextField(5);
        rightPanel.add(ymaxField);

        JButton clipButton = new JButton("Recortar");
        clipButton.addActionListener(new ClipListener());
        rightPanel.add(clipButton);

        JButton clearButton = new JButton("Limpar");
        clearButton.addActionListener(e -> {
            points.clear();
            winMin = null;
            winMax = null;
            xminField.setText("");
            yminField.setText("");
            xmaxField.setText("");
            ymaxField.setText("");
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

    private class ClipListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int xmin = Integer.parseInt(xminField.getText());
                int ymin = Integer.parseInt(yminField.getText());
                int xmax = Integer.parseInt(xmaxField.getText());
                int ymax = Integer.parseInt(ymaxField.getText());

                if (xmin >= xmax || ymin >= ymax) {
                    JOptionPane.showMessageDialog(null, "Janela de recorte inválida: Xmin < Xmax e Ymin < Ymax.");
                    return;
                }

                if (points.size() < 3) {
                    JOptionPane.showMessageDialog(null, "Adicione pelo menos 3 pontos para formar um polígono.");
                    return;
                }

                gridPanel.clear();
                gridPanel.setClipWindow(xmin, ymin, xmax, ymax);

                // Converter points para List<Vertex>
                List<Vertex> subject = new ArrayList<>();
                for (Point p : points) {
                    subject.add(new Vertex(p.x, p.y));
                }

                List<Vertex> clipped = clipPolygon(subject, xmin, ymin, xmax, ymax);

                // Desenhar o polígono recortado
                if (!clipped.isEmpty()) {
                    for (int i = 0; i < clipped.size() - 1; i++) {
                        Vertex v1 = clipped.get(i);
                        Vertex v2 = clipped.get(i + 1);
                        drawLine((int) Math.round(v1.x), (int) Math.round(v1.y),
                                 (int) Math.round(v2.x), (int) Math.round(v2.y));
                    }
                    // Fechar o polígono
                    Vertex vFirst = clipped.get(0);
                    Vertex vLast = clipped.get(clipped.size() - 1);
                    drawLine((int) Math.round(vLast.x), (int) Math.round(vLast.y),
                             (int) Math.round(vFirst.x), (int) Math.round(vFirst.y));
                }

                gridPanel.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores inteiros válidos para a janela.");
            }
        }
    }

    private List<Vertex> clipPolygon(List<Vertex> subject, int xmin, int ymin, int xmax, int ymax) {
        List<Vertex> output = new ArrayList<>(subject);
        int[][] clipEdges = {
            {xmin, ymin, xmin, ymax}, // Left: x = xmin
            {xmax, ymin, xmax, ymax}, // Right: x = xmax
            {xmin, ymin, xmax, ymin}, // Bottom: y = ymin
            {xmin, ymax, xmax, ymax}  // Top: y = ymax
        };

        for (int edge = 0; edge < 4; edge++) {
            List<Vertex> input = new ArrayList<>(output);
            output.clear();
            if (input.isEmpty()) return output;

            Vertex prev = input.get(input.size() - 1);
            boolean prevInside = isInside(prev, edge, xmin, ymin, xmax, ymax);

            for (Vertex curr : input) {
                boolean currInside = isInside(curr, edge, xmin, ymin, xmax, ymax);

                if (currInside) {
                    if (!prevInside) {
                        output.add(computeIntersection(prev, curr, edge, xmin, ymin, xmax, ymax));
                    }
                    output.add(curr);
                } else if (prevInside) {
                    output.add(computeIntersection(prev, curr, edge, xmin, ymin, xmax, ymax));
                }

                prev = curr;
                prevInside = currInside;
            }
        }
        return output;
    }

    private boolean isInside(Vertex p, int edge, int xmin, int ymin, int xmax, int ymax) {
        switch (edge) {
            case 0: return p.x >= xmin; // Left
            case 1: return p.x <= xmax; // Right
            case 2: return p.y >= ymin; // Bottom
            case 3: return p.y <= ymax; // Top
            default: return false;
        }
    }

    private Vertex computeIntersection(Vertex p1, Vertex p2, int edge, int xmin, int ymin, int xmax, int ymax) {
        double x1 = p1.x, y1 = p1.y;
        double x2 = p2.x, y2 = p2.y;
        double x, y;

        switch (edge) {
            case 0: // Left: x = xmin
                x = xmin;
                y = y1 + (y2 - y1) * (x - x1) / (x2 - x1);
                break;
            case 1: // Right: x = xmax
                x = xmax;
                y = y1 + (y2 - y1) * (x - x1) / (x2 - x1);
                break;
            case 2: // Bottom: y = ymin
                y = ymin;
                x = x1 + (x2 - x1) * (y - y1) / (y2 - y1);
                break;
            case 3: // Top: y = ymax
                y = ymax;
                x = x1 + (x2 - x1) * (y - y1) / (y2 - y1);
                break;
            default:
                x = 0;
                y = 0;
        }
        return new Vertex(x, y);
    }
}

class Vertex {
    double x, y;

    Vertex(double x, double y) {
        this.x = x;
        this.y = y;
    }
}
