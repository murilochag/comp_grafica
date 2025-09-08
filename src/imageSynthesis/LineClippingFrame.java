package imageSynthesis;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

class LineClippingFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private JTextField x1Field, y1Field, x2Field, y2Field;
    private JTextField xminField, yminField, xmaxField, ymaxField;
    private Point p1, p2, winMin, winMax;

    public LineClippingFrame() {
        setTitle("Recorte de Linha");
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
                    // Modo linha
                    if (p1 == null) {
                        p1 = new Point(userX, userY);
                        x1Field.setText(String.valueOf(userX));
                        y1Field.setText(String.valueOf(userY));
                    } else {
                        p2 = new Point(userX, userY);
                        x2Field.setText(String.valueOf(userX));
                        y2Field.setText(String.valueOf(userY));
                    }
                }
            }
        });

        JPanel rightPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        rightPanel.add(new JLabel("Linha X1:"));
        x1Field = new JTextField(5);
        rightPanel.add(x1Field);

        rightPanel.add(new JLabel("Linha Y1:"));
        y1Field = new JTextField(5);
        rightPanel.add(y1Field);

        rightPanel.add(new JLabel("Linha X2:"));
        x2Field = new JTextField(5);
        rightPanel.add(x2Field);

        rightPanel.add(new JLabel("Linha Y2:"));
        y2Field = new JTextField(5);
        rightPanel.add(y2Field);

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

        JButton drawButton = new JButton("Desenhar");
        drawButton.addActionListener(new DrawClipListener());
        rightPanel.add(drawButton);

        JButton clearButton = new JButton("Limpar");
        clearButton.addActionListener(e -> {
            gridPanel.clear();
            p1 = null;
            p2 = null;
            winMin = null;
            winMax = null;
            x1Field.setText("");
            y1Field.setText("");
            x2Field.setText("");
            y2Field.setText("");
            xminField.setText("");
            yminField.setText("");
            xmaxField.setText("");
            ymaxField.setText("");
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

    private class DrawClipListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int x1 = Integer.parseInt(x1Field.getText());
                int y1 = Integer.parseInt(y1Field.getText());
                int x2 = Integer.parseInt(x2Field.getText());
                int y2 = Integer.parseInt(y2Field.getText());
                int xmin = Integer.parseInt(xminField.getText());
                int ymin = Integer.parseInt(yminField.getText());
                int xmax = Integer.parseInt(xmaxField.getText());
                int ymax = Integer.parseInt(ymaxField.getText());

                if (Math.abs(x1) > 22 || Math.abs(y1) > 22 || Math.abs(x2) > 22 || Math.abs(y2) > 22 ||
                    Math.abs(xmin) > 22 || Math.abs(ymin) > 22 || Math.abs(xmax) > 22 || Math.abs(ymax) > 22) {
                    JOptionPane.showMessageDialog(null, "Coordenadas devem estar entre -22 e 22.");
                    return;
                }

                if (xmin >= xmax || ymin >= ymax) {
                    JOptionPane.showMessageDialog(null, "Janela de recorte inválida: Xmin < Xmax e Ymin < Ymax.");
                    return;
                }

                gridPanel.clear();
                gridPanel.setClipWindow(xmin, ymin, xmax, ymax);
                clipAndDraw(x1, y1, x2, y2, xmin, ymin, xmax, ymax, 0);
                gridPanel.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores inteiros válidos.");
            }
        }
    }

    private void clipAndDraw(double x1, double y1, double x2, double y2,
                             double xmin, double ymin, double xmax, double ymax, int depth) {
        if (depth > 20) {
            return; // Limite de profundidade para evitar recursão infinita
        }

        int code1 = computeCode(x1, y1, xmin, ymin, xmax, ymax);
        int code2 = computeCode(x2, y2, xmin, ymin, xmax, ymax);

        if ((code1 | code2) == 0) {
            // Aceita: desenha a linha
            bresenhamLine((int) Math.round(x1), (int) Math.round(y1),
                          (int) Math.round(x2), (int) Math.round(y2));
        } else if ((code1 & code2) != 0) {
            // Rejeita: descarta
            return;
        } else {
            // Subdivide
            double mx = (x1 + x2) / 2.0;
            double my = (y1 + y2) / 2.0;
            clipAndDraw(x1, y1, mx, my, xmin, ymin, xmax, ymax, depth + 1);
            clipAndDraw(mx, my, x2, y2, xmin, ymin, xmax, ymax, depth + 1);
        }
    }

    private int computeCode(double x, double y, double xmin, double ymin, double xmax, double ymax) {
        int code = 0;
        if (x < xmin) code |= 1; // Esquerda
        if (x > xmax) code |= 2; // Direita
        if (y < ymin) code |= 4; // Abaixo
        if (y > ymax) code |= 8; // Acima
        return code;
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
