package imageSynthesis;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}

class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Aplicação de Computação Gráfica");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 600);
        setLocationRelativeTo(null); // Centralizar na tela

        // Painel principal com BoxLayout vertical
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.DARK_GRAY, 2),
            "Computação Gráfica",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 16),
            Color.DARK_GRAY
        ));
        mainPanel.setBackground(Color.WHITE);

        // Configuração do estilo dos botões
        Dimension buttonSize = new Dimension(300, 40);
        Font buttonFont = new Font("SansSerif", Font.BOLD, 14);
        Color buttonColor = new Color(70, 130, 180); // Azul suave
        Color textColor = Color.WHITE;

        // Botão Bresenham - Linha
        JButton bresenhamButton = new JButton("Bresenham - Linha");
        styleButton(bresenhamButton, buttonSize, buttonFont, buttonColor, textColor);
        bresenhamButton.addActionListener(e -> {
            BresenhamLineFrame lineFrame = new BresenhamLineFrame();
            lineFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(bresenhamButton);

        // Botão Círculo
        JButton circleButton = new JButton("Círculo");
        styleButton(circleButton, buttonSize, buttonFont, buttonColor, textColor);
        circleButton.addActionListener(e -> {
            CircleFrame circleFrame = new CircleFrame();
            circleFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(circleButton);
        
        JButton ellipseButton = new JButton("Elipse");
        styleButton(ellipseButton, buttonSize, buttonFont, buttonColor, textColor);
        ellipseButton.addActionListener(e -> {
            EllipseFrame ellipseFrame = new EllipseFrame();
            ellipseFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(ellipseButton);
        
        // Botão Curva
        JButton curveButton = new JButton("Bézier - Curva");
        styleButton(curveButton, buttonSize, buttonFont, buttonColor, textColor);
        curveButton.addActionListener(e -> {
            BezierCurveFrame bezierCurveFrame = new BezierCurveFrame();
            bezierCurveFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(curveButton);

        // Botão Polilinha
        JButton polylineButton = new JButton("Polilinha");
        styleButton(polylineButton, buttonSize, buttonFont, buttonColor, textColor);
        polylineButton.addActionListener(e -> {
            PolylineFrame polylineFrame = new PolylineFrame();
            polylineFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(polylineButton);

        // Botão Preenchimento Recursivo
        JButton recursiveFillButton = new JButton("Preenchimento Recursivo");
        styleButton(recursiveFillButton, buttonSize, buttonFont, buttonColor, textColor);
        recursiveFillButton.addActionListener(e -> {
            RecursiveFillFrame recursiveFrame = new RecursiveFillFrame();
            recursiveFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(recursiveFillButton);

        // Botão Preenchimento por Varredura
        JButton scanlineFillButton = new JButton("Preenchimento por Varredura");
        styleButton(scanlineFillButton, buttonSize, buttonFont, buttonColor, textColor);
        scanlineFillButton.addActionListener(e -> {
            ScanlineFillFrame scanlineFrame = new ScanlineFillFrame();
            scanlineFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(scanlineFillButton);

        // Botão Recorte de Linha
        JButton clippingButton = new JButton("Recorte de Linha");
        styleButton(clippingButton, buttonSize, buttonFont, buttonColor, textColor);
        clippingButton.addActionListener(e -> {
            LineClippingFrame clippingFrame = new LineClippingFrame();
            clippingFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(clippingButton);

        // Botão Recorte de Polígono
        JButton polygonClippingButton = new JButton("Recorte de Polígono");
        styleButton(polygonClippingButton, buttonSize, buttonFont, buttonColor, textColor);
        polygonClippingButton.addActionListener(e -> {
            PolygonClippingFrame polygonClippingFrame = new PolygonClippingFrame();
            polygonClippingFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(polygonClippingButton);

        // Botão Transformações 2D
        JButton transformationButton = new JButton("Transformações 2D");
        styleButton(transformationButton, buttonSize, buttonFont, buttonColor, textColor);
        transformationButton.addActionListener(e -> {
            TransformationsFrame transformationsFrame = new TransformationsFrame();
            transformationsFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(transformationButton);

        // Botão Projeções 3D
        JButton projectionsButton = new JButton("Projeções 3D");
        styleButton(projectionsButton, buttonSize, buttonFont, buttonColor, textColor);
        projectionsButton.addActionListener(e -> {
            ProjectionsFrame projectionsFrame = new ProjectionsFrame();
            projectionsFrame.setVisible(true);
        });
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(projectionsButton);

        // Adicionar painel principal ao frame
        add(mainPanel);

        // Centralizar os botões no painel
        mainPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private void styleButton(JButton button, Dimension size, Font font, Color bgColor, Color textColor) {
        button.setPreferredSize(size);
        button.setMaximumSize(size);
        button.setFont(font);
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.DARK_GRAY, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        button.setFocusPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
    }
}