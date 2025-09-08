package imageSynthesis;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PixelGridPanel extends JPanel {
    protected static final int GRID_SIZE = 45; // De -22 a 22 (46 células)
    protected static final int CELL_SIZE = 15; // Tamanho da célula
    protected static final int ORIGIN = (GRID_SIZE / 2) * CELL_SIZE; // Centro da grade

    protected boolean[][] pixels = new boolean[GRID_SIZE][GRID_SIZE]; // Matriz para pixels "acesos"
    private int clipXmin = 0, clipYmin = 0, clipXmax = 0, clipYmax = 0; // Coordenadas da janela de recorte
    private boolean drawClipWindow = false; // Controla se a janela de recorte deve ser desenhada
    private List<Point> vertices = new ArrayList<>(); // Lista de vértices para feedback visual

    public PixelGridPanel() {
        setPreferredSize(new Dimension(GRID_SIZE * CELL_SIZE + 1, GRID_SIZE * CELL_SIZE + 1));
        setBackground(Color.WHITE);
    }

    public void setClipWindow(int xmin, int ymin, int xmax, int ymax) {
        this.clipXmin = xmin;
        this.clipYmin = ymin;
        this.clipXmax = xmax;
        this.clipYmax = ymax;
        this.drawClipWindow = true;
    }

    public void addVertex(int x, int y) {
        vertices.add(new Point(x, y));
    }

    public void clearVertices() {
        vertices.clear();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Desenhar grade
        g.setColor(Color.LIGHT_GRAY);
        for (int i = 0; i <= GRID_SIZE; i++) {
            g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, GRID_SIZE * CELL_SIZE);
            g.drawLine(0, i * CELL_SIZE, GRID_SIZE * CELL_SIZE, i * CELL_SIZE);
        }

        // Desenhar eixos X e Y
        g.setColor(Color.BLACK);
        g.drawLine(0, ORIGIN, GRID_SIZE * CELL_SIZE, ORIGIN); // Eixo X
        g.drawLine(ORIGIN, 0, ORIGIN, GRID_SIZE * CELL_SIZE); // Eixo Y

        // Desenhar janela de recorte, se definida
        if (drawClipWindow) {
            g.setColor(Color.BLUE);
            int x1 = (clipXmin + 22) * CELL_SIZE;
            int y1 = (GRID_SIZE - 1 - (clipYmin + 22)) * CELL_SIZE;
            int x2 = (clipXmax + 22) * CELL_SIZE;
            int y2 = (GRID_SIZE - 1 - (clipYmax + 22)) * CELL_SIZE;
            g.drawRect(x1, y2, (x2 - x1), (y1 - y2));
        }

        // Desenhar pixels acesos
        g.setColor(Color.RED);
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                if (pixels[x][y]) {
                    g.fillRect(x * CELL_SIZE, (GRID_SIZE - 1 - y) * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        // Desenhar vértices como pequenos círculos
        g.setColor(Color.GREEN);
        for (Point v : vertices) {
            int vx = (v.x + 22) * CELL_SIZE + CELL_SIZE / 2 - 3;
            int vy = (GRID_SIZE - 1 - (v.y + 22)) * CELL_SIZE + CELL_SIZE / 2 - 3;
            g.fillOval(vx, vy, 6, 6);
        }

        // Labels para coordenadas
        g.setColor(Color.BLACK);
        for (int i = -22; i <= 22; i++) {
            if (i % 2 == 0) {
                g.drawString(String.valueOf(i), (22 + i) * CELL_SIZE + 5, ORIGIN + 15); // Labels X
                g.drawString(String.valueOf(i), ORIGIN + 5, (22 - i) * CELL_SIZE + 15); // Labels Y
            }
        }
    }

    protected void plot(int x, int y) {
        int gridX = x + 22; // Mapear de -22..22 para 0..45
        int gridY = y + 22;
        if (gridX >= 0 && gridX < GRID_SIZE && gridY >= 0 && gridY < GRID_SIZE) {
            pixels[gridX][gridY] = true;
        }
    }

    protected void clear() {
        pixels = new boolean[GRID_SIZE][GRID_SIZE];
        drawClipWindow = false;
        vertices.clear();
        repaint();
    }
}
