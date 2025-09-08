package imageSynthesis;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class TransformationsFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private List<Vertex> originalVertices = new ArrayList<>();
    private List<Vertex> currentVertices = new ArrayList<>();
    private JTextField rotationAngleField, rotationPivotXField, rotationPivotYField;
    private JTextField translationXField, translationYField;
    private JTextField scaleXField, scaleYField, scaleFixedXField, scaleFixedYField;
    private boolean definingPolygon = true;

    public TransformationsFrame() {
        setTitle("Transformações Geométricas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        gridPanel = new PixelGridPanel();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setPreferredSize(new Dimension(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20, PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20));
        splitPane.setLeftComponent(scrollPane);

        gridPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!definingPolygon && !e.isShiftDown() && !e.isControlDown()) {
                    return; // Só permite cliques para pontos do polígono se definingPolygon for true
                }

                int gridX = e.getX() / PixelGridPanel.CELL_SIZE;
                int row = e.getY() / PixelGridPanel.CELL_SIZE;
                int gridY = PixelGridPanel.GRID_SIZE - 1 - row;
                int userX = gridX - (PixelGridPanel.GRID_SIZE / 2);
                int userY = gridY - (PixelGridPanel.GRID_SIZE / 2);

                if (Math.abs(userX) > 22 || Math.abs(userY) > 22) {
                    JOptionPane.showMessageDialog(null, "Coordenadas devem estar entre -22 e 22.");
                    return;
                }

                if (definingPolygon) {
                    originalVertices.add(new Vertex(userX, userY));
                    currentVertices.add(new Vertex(userX, userY));
                    gridPanel.addVertex(userX, userY); // Adiciona vértice para feedback visual
                    redrawPolygon();
                } else if (e.isShiftDown()) {
                    // Ponto de pivô para rotação
                    rotationPivotXField.setText(String.valueOf(userX));
                    rotationPivotYField.setText(String.valueOf(userY));
                } else if (e.isControlDown()) {
                    // Ponto fixo para escala
                    scaleFixedXField.setText(String.valueOf(userX));
                    scaleFixedYField.setText(String.valueOf(userY));
                }
            }
        });

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel de controle do polígono
        JPanel polygonPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        polygonPanel.setBorder(BorderFactory.createTitledBorder("Controle do Polígono"));
        JButton finishPolygonButton = new JButton("Finalizar Polígono");
        finishPolygonButton.addActionListener(e -> {
            if (originalVertices.size() >= 3) {
                definingPolygon = false;
                redrawPolygon();
            } else {
                JOptionPane.showMessageDialog(null, "Adicione pelo menos 3 pontos para formar um polígono.");
            }
        });
        polygonPanel.add(finishPolygonButton);
        JButton clearButton = new JButton("Limpar");
        clearButton.addActionListener(e -> {
            originalVertices.clear();
            currentVertices.clear();
            gridPanel.clearVertices();
            definingPolygon = true;
            rotationAngleField.setText("");
            rotationPivotXField.setText("");
            rotationPivotYField.setText("");
            translationXField.setText("");
            translationYField.setText("");
            scaleXField.setText("");
            scaleYField.setText("");
            scaleFixedXField.setText("");
            scaleFixedYField.setText("");
            gridPanel.clear();
        });
        polygonPanel.add(clearButton);
        rightPanel.add(polygonPanel);

        // Painel de rotação
        JPanel rotationPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        rotationPanel.setBorder(BorderFactory.createTitledBorder("Rotação"));
        rotationPanel.add(new JLabel("Ângulo (30/45/60):"));
        rotationAngleField = new JTextField(5);
        rotationPanel.add(rotationAngleField);
        rotationPanel.add(new JLabel("Pivô X:"));
        rotationPivotXField = new JTextField(5);
        rotationPanel.add(rotationPivotXField);
        rotationPanel.add(new JLabel("Pivô Y:"));
        rotationPivotYField = new JTextField(5);
        rotationPanel.add(rotationPivotYField);
        JButton rotateButton = new JButton("Aplicar");
        rotateButton.addActionListener(new RotateListener());
        rotationPanel.add(rotateButton);
        rightPanel.add(rotationPanel);

        // Painel de translação
        JPanel translationPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        translationPanel.setBorder(BorderFactory.createTitledBorder("Translação"));
        translationPanel.add(new JLabel("Deslocamento X:"));
        translationXField = new JTextField(5);
        translationPanel.add(translationXField);
        translationPanel.add(new JLabel("Deslocamento Y:"));
        translationYField = new JTextField(5);
        translationPanel.add(translationYField);
        JButton translateButton = new JButton("Aplicar");
        translateButton.addActionListener(new TranslateListener());
        translationPanel.add(translateButton);
        rightPanel.add(translationPanel);

        // Painel de escala
        JPanel scalePanel = new JPanel(new GridLayout(5, 2, 5, 5));
        scalePanel.setBorder(BorderFactory.createTitledBorder("Escala"));
        scalePanel.add(new JLabel("Fator X:"));
        scaleXField = new JTextField(5);
        scalePanel.add(scaleXField);
        scalePanel.add(new JLabel("Fator Y:"));
        scaleYField = new JTextField(5);
        scalePanel.add(scaleYField);
        scalePanel.add(new JLabel("Ponto Fixo X:"));
        scaleFixedXField = new JTextField(5);
        scalePanel.add(scaleFixedXField);
        scalePanel.add(new JLabel("Ponto Fixo Y:"));
        scaleFixedYField = new JTextField(5);
        scalePanel.add(scaleFixedYField);
        JButton scaleButton = new JButton("Aplicar");
        scaleButton.addActionListener(new ScaleListener());
        scalePanel.add(scaleButton);
        rightPanel.add(scalePanel);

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
        if (currentVertices.size() < 2) return;
        for (int i = 0; i < currentVertices.size() - 1; i++) {
            Vertex v1 = currentVertices.get(i);
            Vertex v2 = currentVertices.get(i + 1);
            drawLine((int) Math.round(v1.x), (int) Math.round(v1.y), (int) Math.round(v2.x), (int) Math.round(v2.y));
        }
        if (currentVertices.size() >= 3) {
            Vertex vLast = currentVertices.get(currentVertices.size() - 1);
            Vertex vFirst = currentVertices.get(0);
            drawLine((int) Math.round(vLast.x), (int) Math.round(vLast.y), (int) Math.round(vFirst.x), (int) Math.round(vFirst.y));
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
            if (Math.abs(x1) <= 22 && Math.abs(y1) <= 22) {
                gridPanel.plot(x1, y1);
            }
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

    private class RotateListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (definingPolygon) {
                JOptionPane.showMessageDialog(null, "Finalize o polígono primeiro.");
                return;
            }
            try {
                double angle = Double.parseDouble(rotationAngleField.getText());
                if (angle != 30 && angle != 45 && angle != 60) {
                    JOptionPane.showMessageDialog(null, "Ângulo deve ser 30, 45 ou 60 graus.");
                    return;
                }
                double pivotX = Double.parseDouble(rotationPivotXField.getText());
                double pivotY = Double.parseDouble(rotationPivotYField.getText());

                if (Math.abs(pivotX) > 22 || Math.abs(pivotY) > 22) {
                    JOptionPane.showMessageDialog(null, "Ponto de pivô deve estar entre -22 e 22.");
                    return;
                }

                double rad = Math.toRadians(angle);
                double cos = Math.cos(rad);
                double sin = Math.sin(rad);

                for (Vertex v : currentVertices) {
                    double dx = v.x - pivotX;
                    double dy = v.y - pivotY;
                    v.x = pivotX + dx * cos - dy * sin;
                    v.y = pivotY + dx * sin + dy * cos;
                }
                redrawPolygon();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores válidos para rotação.");
            }
        }
    }

    private class TranslateListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (definingPolygon) {
                JOptionPane.showMessageDialog(null, "Finalize o polígono primeiro.");
                return;
            }
            try {
                double tx = Double.parseDouble(translationXField.getText());
                double ty = Double.parseDouble(translationYField.getText());

                for (Vertex v : currentVertices) {
                    v.x += tx;
                    v.y += ty;
                }
                redrawPolygon();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores válidos para translação.");
            }
        }
    }

    private class ScaleListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (definingPolygon) {
                JOptionPane.showMessageDialog(null, "Finalize o polígono primeiro.");
                return;
            }
            try {
                double sx = Double.parseDouble(scaleXField.getText());
                double sy = Double.parseDouble(scaleYField.getText());
                double fixedX = Double.parseDouble(scaleFixedXField.getText());
                double fixedY = Double.parseDouble(scaleFixedYField.getText());

                if (Math.abs(fixedX) > 22 || Math.abs(fixedY) > 22) {
                    JOptionPane.showMessageDialog(null, "Ponto fixo deve estar entre -22 e 22.");
                    return;
                }

                for (Vertex v : currentVertices) {
                    double dx = v.x - fixedX;
                    double dy = v.y - fixedY;
                    v.x = fixedX + dx * sx;
                    v.y = fixedY + dy * sy;
                }
                redrawPolygon();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores válidos para escala.");
            }
        }
    }
}
