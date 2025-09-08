package imageSynthesis;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

class Vertex3D {
    double x, y, z;

    Vertex3D(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}

class Vertex2D {
    double x, y;

    Vertex2D(double x, double y) {
        this.x = x;
        this.y = y;
    }
}

class Edge {
    int start, end;

    Edge(int start, int end) {
        this.start = start;
        this.end = end;
    }
}

public class ProjectionsFrame extends JFrame {
    private PixelGridPanel gridPanel;
    private List<Vertex3D> vertices = new ArrayList<>();
    private List<Edge> edges = new ArrayList<>();
    private JRadioButton orthoButton, perspectiveButton, cavalierButton, cabinetButton;
    private JTextField vertexXField, vertexYField, vertexZField;
    private JTextField edgeStartField, edgeEndField;
    private JTextField cameraXField, cameraYField;

    public ProjectionsFrame() {
        setTitle("Projeções 3D - Ortogonal, Perspectiva, Cavalier e Cabinet");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        gridPanel = new PixelGridPanel();
        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setPreferredSize(new Dimension(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20, PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20));
        splitPane.setLeftComponent(scrollPane);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Painel para formas prontas
        JPanel shapesPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        shapesPanel.setBorder(BorderFactory.createTitledBorder("Formas Prontas"));
        JButton cubeButton = new JButton("Desenhar Cubo");
        cubeButton.addActionListener(new CubeListener());
        shapesPanel.add(cubeButton);
        JButton pyramidButton = new JButton("Desenhar Pirâmide");
        pyramidButton.addActionListener(new PyramidListener());
        shapesPanel.add(pyramidButton);
        rightPanel.add(shapesPanel);

        // Painel para entrada manual
        JPanel manualPanel = new JPanel(new GridBagLayout());
        manualPanel.setBorder(BorderFactory.createTitledBorder("Definir Objeto 3D"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // espaçamento
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Vértice X
        gbc.gridx = 0; gbc.gridy = 0;
        manualPanel.add(new JLabel("Vértice X:"), gbc);
        gbc.gridx = 1;
        vertexXField = new JTextField(5);
        manualPanel.add(vertexXField, gbc);

        // Vértice Y
        gbc.gridx = 0; gbc.gridy = 1;
        manualPanel.add(new JLabel("Vértice Y:"), gbc);
        gbc.gridx = 1;
        vertexYField = new JTextField(5);
        manualPanel.add(vertexYField, gbc);

        // Vértice Z
        gbc.gridx = 0; gbc.gridy = 2;
        manualPanel.add(new JLabel("Vértice Z:"), gbc);
        gbc.gridx = 1;
        vertexZField = new JTextField(5);
        manualPanel.add(vertexZField, gbc);

        // Botão Adicionar Vértice (ocupa 2 colunas)
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton addVertexButton = new JButton("Adicionar Vértice");
        addVertexButton.addActionListener(new AddVertexListener());
        manualPanel.add(addVertexButton, gbc);
        gbc.gridwidth = 1; // volta ao normal

        // Aresta (índices)
        gbc.gridx = 0; gbc.gridy = 4;
        manualPanel.add(new JLabel("Aresta (índices):"), gbc);
        gbc.gridx = 1;
        edgeStartField = new JTextField(5);
        manualPanel.add(edgeStartField, gbc);

        // "para"
        gbc.gridx = 0; gbc.gridy = 5;
        manualPanel.add(new JLabel("para"), gbc);
        gbc.gridx = 1;
        edgeEndField = new JTextField(5);
        manualPanel.add(edgeEndField, gbc);

        // Botão Adicionar Aresta (ocupa 2 colunas)
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JButton addEdgeButton = new JButton("Adicionar Aresta");
        addEdgeButton.addActionListener(new AddEdgeListener());
        manualPanel.add(addEdgeButton, gbc);

        rightPanel.add(manualPanel);


        // Painel para tipo de projeção
        JPanel projectionPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        projectionPanel.setBorder(BorderFactory.createTitledBorder("Tipo de Projeção"));
        orthoButton = new JRadioButton("Ortogonal", true);
        perspectiveButton = new JRadioButton("Perspectiva");
        cavalierButton = new JRadioButton("Cavalier");
        cabinetButton = new JRadioButton("Cabinet");
        ButtonGroup projectionGroup = new ButtonGroup();
        projectionGroup.add(orthoButton);
        projectionGroup.add(perspectiveButton);
        projectionGroup.add(cavalierButton);
        projectionGroup.add(cabinetButton);
        projectionPanel.add(orthoButton);
        projectionPanel.add(perspectiveButton);
        projectionPanel.add(cavalierButton);
        projectionPanel.add(cabinetButton);
        rightPanel.add(projectionPanel);

        // Painel para parâmetros da câmera
        JPanel cameraPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        cameraPanel.setBorder(BorderFactory.createTitledBorder("Câmera (Perspectiva)"));
        cameraPanel.add(new JLabel("Deslocamento X:"));
        cameraXField = new JTextField("0");
        cameraPanel.add(cameraXField);
        cameraPanel.add(new JLabel("Deslocamento Y:"));
        cameraYField = new JTextField("0");
        cameraPanel.add(cameraYField);
        rightPanel.add(cameraPanel);

        // Painel para projeção e limpeza
        JPanel controlPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Controle"));
        JButton projectButton = new JButton("Projetar");
        projectButton.addActionListener(new ProjectListener());
        controlPanel.add(projectButton);
        JButton clearButton = new JButton("Limpar");
        clearButton.addActionListener(e -> {
            vertices.clear();
            edges.clear();
            vertexXField.setText("");
            vertexYField.setText("");
            vertexZField.setText("");
            edgeStartField.setText("");
            edgeEndField.setText("");
            cameraXField.setText("0");
            cameraYField.setText("0");
            gridPanel.clear();
        });
        controlPanel.add(clearButton);
        rightPanel.add(controlPanel);

        splitPane.setRightComponent(rightPanel);
        splitPane.setDividerLocation(PixelGridPanel.GRID_SIZE * PixelGridPanel.CELL_SIZE + 20);
        add(splitPane);

        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    private class CubeListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            vertices.clear();
            edges.clear();

            // Vértices do cubo (de -5 a 5 em cada dimensão)
            double size = 5;
            vertices.add(new Vertex3D(-size, -size, -size)); // 0
            vertices.add(new Vertex3D(size, -size, -size));  // 1
            vertices.add(new Vertex3D(size, size, -size));   // 2
            vertices.add(new Vertex3D(-size, size, -size));  // 3
            vertices.add(new Vertex3D(-size, -size, size));  // 4
            vertices.add(new Vertex3D(size, -size, size));   // 5
            vertices.add(new Vertex3D(size, size, size));    // 6
            vertices.add(new Vertex3D(-size, size, size));   // 7

            // Arestas do cubo
            edges.add(new Edge(0, 1));
            edges.add(new Edge(1, 2));
            edges.add(new Edge(2, 3));
            edges.add(new Edge(3, 0));
            edges.add(new Edge(4, 5));
            edges.add(new Edge(5, 6));
            edges.add(new Edge(6, 7));
            edges.add(new Edge(7, 4));
            edges.add(new Edge(0, 4));
            edges.add(new Edge(1, 5));
            edges.add(new Edge(2, 6));
            edges.add(new Edge(3, 7));
        }
    }

    private class PyramidListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            vertices.clear();
            edges.clear();

            // Vértices da pirâmide (base no plano XZ, altura em Y, vista de frente)
            double base = 5;
            double height = 10;
            vertices.add(new Vertex3D(-base, 0, -base)); // 0: base
            vertices.add(new Vertex3D(base, 0, -base));  // 1: base
            vertices.add(new Vertex3D(base, 0, base));   // 2: base
            vertices.add(new Vertex3D(-base, 0, base));  // 3: base
            vertices.add(new Vertex3D(0, height, 0));    // 4: ápice

            // Arestas da pirâmide
            edges.add(new Edge(0, 1));
            edges.add(new Edge(1, 2));
            edges.add(new Edge(2, 3));
            edges.add(new Edge(3, 0));
            edges.add(new Edge(0, 4));
            edges.add(new Edge(1, 4));
            edges.add(new Edge(2, 4));
            edges.add(new Edge(3, 4));
        }
    }

    private class AddVertexListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                double x = Double.parseDouble(vertexXField.getText());
                double y = Double.parseDouble(vertexYField.getText());
                double z = Double.parseDouble(vertexZField.getText());
                if (Math.abs(x) > 22 || Math.abs(y) > 22 || Math.abs(z) > 22) {
                    JOptionPane.showMessageDialog(null, "Coordenadas devem estar entre -22 e 22.");
                    return;
                }
                vertices.add(new Vertex3D(x, y, z));
                vertexXField.setText("");
                vertexYField.setText("");
                vertexZField.setText("");
                JOptionPane.showMessageDialog(null, "Vértice " + (vertices.size() - 1) + " adicionado: (" + x + ", " + y + ", " + z + ")");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira valores válidos para X, Y, Z.");
            }
        }
    }

    private class AddEdgeListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                int start = Integer.parseInt(edgeStartField.getText());
                int end = Integer.parseInt(edgeEndField.getText());
                if (start < 0 || start >= vertices.size() || end < 0 || end >= vertices.size()) {
                    JOptionPane.showMessageDialog(null, "Índices de vértices inválidos.");
                    return;
                }
                edges.add(new Edge(start, end));
                edgeStartField.setText("");
                edgeEndField.setText("");
                JOptionPane.showMessageDialog(null, "Aresta adicionada: " + start + " -> " + end);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Insira índices válidos para a aresta.");
            }
        }
    }

    private class ProjectListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (vertices.isEmpty() || edges.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Adicione vértices e arestas primeiro (ou selecione uma forma).");
                return;
            }

            double cameraX = 0, cameraY = 0;
            if (perspectiveButton.isSelected()) {
                try {
                    cameraX = Double.parseDouble(cameraXField.getText());
                    cameraY = Double.parseDouble(cameraYField.getText());
                    if (Math.abs(cameraX) > 22 || Math.abs(cameraY) > 22) {
                        JOptionPane.showMessageDialog(null, "Deslocamentos X/Y devem estar entre -22 e 22. Usando 0.");
                        cameraX = 0;
                        cameraY = 0;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(null, "Deslocamentos X/Y inválidos. Usando 0.");
                    cameraX = 0;
                    cameraY = 0;
                }
            }

            gridPanel.clear();

            // Projetar vértices para 2D
            List<Vertex2D> projected = new ArrayList<>();
            double d = 20; // Distância fixa para perspectiva
            double angle = Math.toRadians(45); // Ângulo para Cavalier e Cabinet
            double zScaleCavalier = 1.0;
            double zScaleCabinet = 0.5;

            for (Vertex3D v : vertices) {
                double px, py;
                if (orthoButton.isSelected()) {
                    px = v.x;
                    py = v.y; // Projeção ortogonal (ignora z)
                } else if (perspectiveButton.isSelected()) {
                    double denom = v.z + d;
                    px = (v.x - cameraX) * d / (denom != 0 ? denom : 1);
                    py = (v.y - cameraY) * d / (denom != 0 ? denom : 1);
                } else if (cavalierButton.isSelected()) {
                    px = v.x + v.z * zScaleCavalier * Math.cos(angle);
                    py = v.y + v.z * zScaleCavalier * Math.sin(angle);
                } else {
                    px = v.x + v.z * zScaleCabinet * Math.cos(angle);
                    py = v.y + v.z * zScaleCabinet * Math.sin(angle);
                }
                projected.add(new Vertex2D(px, py));
                gridPanel.addVertex((int) Math.round(px), (int) Math.round(py));
            }

            // Rasterizar arestas com Bresenham
            for (Edge edge : edges) {
                Vertex2D p1 = projected.get(edge.start);
                Vertex2D p2 = projected.get(edge.end);
                drawLine((int) Math.round(p1.x), (int) Math.round(p1.y), (int) Math.round(p2.x), (int) Math.round(p2.y));
            }

            gridPanel.repaint();
        }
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
}
