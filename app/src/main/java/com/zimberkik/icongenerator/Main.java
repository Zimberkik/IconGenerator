package com.zimberkik.icongenerator;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Random;
import java.util.Stack;
import java.util.function.Consumer;

public class Main {
    private static String lastSavePath = "C:\\Users\\NAVI\\Documents\\Icons for minecraft •";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Icon Generator");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 800); 
            frame.setResizable(false); 
            frame.setLocationRelativeTo(null);
            frame.setIconImage(createAppIcon());

            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1)); 
            mainPanel.setBackground(new Color(35, 35, 35));

            PixelCanvas canvas = new PixelCanvas();

            // --- ЛЕВАЯ ПАНЕЛЬ ---
            JPanel toolsPanel = new JPanel();
            toolsPanel.setLayout(new BoxLayout(toolsPanel, BoxLayout.Y_AXIS));
            toolsPanel.setPreferredSize(new Dimension(330, 0));
            toolsPanel.setBackground(new Color(45, 45, 45));
            toolsPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(80, 80, 80)));

            toolsPanel.add(Box.createVerticalGlue()); 

            // 0. РАЗМЕР ХОЛСТА
            JLabel sizeLabel = new JLabel("РАЗМЕР ХОЛСТА");
            sizeLabel.setForeground(Color.LIGHT_GRAY);
            sizeLabel.setFont(new Font("Arial", Font.BOLD, 12));
            sizeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            toolsPanel.add(sizeLabel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

            String[] sizes = {"16x16", "32x32", "64x64", "128x128", "256x256"};
            JComboBox<String> sizeSelector = new JComboBox<>(sizes);
            sizeSelector.setMaximumSize(new Dimension(260, 28));
            sizeSelector.setAlignmentX(Component.CENTER_ALIGNMENT);
            sizeSelector.setSelectedIndex(3); // Выбираем 128x128 по умолчанию
            sizeSelector.addActionListener(e -> {
                int size = Integer.parseInt(((String) sizeSelector.getSelectedItem()).split("x")[0]);
                canvas.setGridSize(size);
            });
            toolsPanel.add(sizeSelector);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            // 1. ПАЛИТРА
            JLabel colorLabel = new JLabel("ПАЛИТРА");
            colorLabel.setForeground(Color.LIGHT_GRAY);
            colorLabel.setFont(new Font("Arial", Font.BOLD, 12));
            colorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            toolsPanel.add(colorLabel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

            JPanel palettePanel = new JPanel(new GridLayout(3, 10, 3, 3)); 
            palettePanel.setBackground(new Color(45, 45, 45));
            palettePanel.setMaximumSize(new Dimension(290, 80)); 
            palettePanel.setAlignmentX(Component.CENTER_ALIGNMENT); 
            
            Color[] colors = {
                new Color(0,0,0), new Color(70,70,70), new Color(140,140,140), new Color(200,200,200), new Color(255,255,255), 
                new Color(128,0,128), new Color(255,0,255), new Color(255,192,203), new Color(75,0,130), new Color(139,0,139),
                new Color(139,0,0), new Color(255,0,0), new Color(255,69,0), new Color(255,165,0), new Color(255,215,0), 
                new Color(255,255,0), new Color(173,255,47), new Color(0,128,0), new Color(50,205,50), new Color(0,250,154),
                new Color(0,128,128), new Color(0,255,255), new Color(0,191,255), new Color(0,0,255), new Color(0,0,128), 
                new Color(160,82,45), new Color(139,69,19), new Color(210,105,30), new Color(222,184,135), new Color(245,222,179)
            };

            JButton[] paletteButtons = new JButton[30];
            for (int i = 0; i < 30; i++) {
                JButton btn = new JButton();
                btn.setBackground(colors[i]);
                btn.setPreferredSize(new Dimension(20, 20)); 
                btn.setFocusPainted(false);
                btn.setMargin(new Insets(0,0,0,0));
                btn.setBorder(BorderFactory.createLineBorder(new Color(30,30,30), 1));
                final Color c = colors[i];
                btn.addActionListener(e -> canvas.setCurrentColor(c));
                paletteButtons[i] = btn;
                palettePanel.add(btn);
            }
            toolsPanel.add(palettePanel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            Consumer<Color> updatePaletteSelection = (c) -> {
                for (JButton btn : paletteButtons) {
                    if (btn.getBackground().equals(c)) {
                        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2)); 
                    } else {
                        btn.setBorder(BorderFactory.createLineBorder(new Color(30,30,30), 1)); 
                    }
                }
            };
            canvas.setColorChangeListener(updatePaletteSelection);
            updatePaletteSelection.accept(Color.WHITE);

            // 2. ИНСТРУМЕНТЫ
            JLabel toolLabel = new JLabel("ИНСТРУМЕНТЫ");
            toolLabel.setForeground(Color.LIGHT_GRAY);
            toolLabel.setFont(new Font("Arial", Font.BOLD, 12));
            toolLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            toolsPanel.add(toolLabel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

            JPanel toolButtons = new JPanel(new GridLayout(3, 2, 5, 5)); 
            toolButtons.setBackground(new Color(45, 45, 45));
            toolButtons.setMaximumSize(new Dimension(270, 100));
            toolButtons.setAlignmentX(Component.CENTER_ALIGNMENT); 

            JButton brushBtn = createStyledButton("Кисть (B)");
            JButton eraserBtn = createStyledButton("Ластик (E)");
            JButton fillBtn = createStyledButton("Заливка (F)");
            JButton pipetteBtn = createStyledButton("Пипетка (I)");
            JButton clearBtn = createStyledButton("Очистить (C)");
            JButton randomBtn = createStyledButton("Рандом (R)");

            brushBtn.addActionListener(e -> canvas.setCurrentTool(PixelCanvas.TOOL_BRUSH));
            eraserBtn.addActionListener(e -> canvas.setCurrentTool(PixelCanvas.TOOL_ERASER));
            fillBtn.addActionListener(e -> canvas.setCurrentTool(PixelCanvas.TOOL_FILL));
            pipetteBtn.addActionListener(e -> canvas.setCurrentTool(PixelCanvas.TOOL_PIPETTE));
            clearBtn.addActionListener(e -> canvas.clearCanvas());
            randomBtn.addActionListener(e -> canvas.generateMegaRandomIcon());

            toolButtons.add(brushBtn);
            toolButtons.add(eraserBtn);
            toolButtons.add(fillBtn);
            toolButtons.add(pipetteBtn);
            toolButtons.add(clearBtn);
            toolButtons.add(randomBtn);
            
            toolsPanel.add(toolButtons);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            // 3. ФИГУРЫ
            JLabel shapeLabel = new JLabel("ФИГУРЫ");
            shapeLabel.setForeground(Color.LIGHT_GRAY);
            shapeLabel.setFont(new Font("Arial", Font.BOLD, 12));
            shapeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            toolsPanel.add(shapeLabel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

            JPanel shapeButtons = new JPanel(new GridLayout(1, 3, 5, 5)); 
            shapeButtons.setBackground(new Color(45, 45, 45));
            shapeButtons.setMaximumSize(new Dimension(290, 28)); 
            shapeButtons.setAlignmentX(Component.CENTER_ALIGNMENT); 

            JButton lineBtn = createStyledButton("Линия (L)");
            JButton rectBtn = createStyledButton("Квадрат (S)");
            JButton circleBtn = createStyledButton("Круг (O)");

            lineBtn.addActionListener(e -> canvas.setCurrentTool(PixelCanvas.TOOL_LINE));
            rectBtn.addActionListener(e -> canvas.setCurrentTool(PixelCanvas.TOOL_RECT));
            circleBtn.addActionListener(e -> canvas.setCurrentTool(PixelCanvas.TOOL_CIRCLE));

            shapeButtons.add(lineBtn);
            shapeButtons.add(rectBtn);
            shapeButtons.add(circleBtn);

            toolsPanel.add(shapeButtons);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            // 4. ТЕКСТ
            JLabel textLabel = new JLabel("ТЕКСТ");
            textLabel.setForeground(Color.LIGHT_GRAY);
            textLabel.setFont(new Font("Arial", Font.BOLD, 12));
            textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            toolsPanel.add(textLabel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

            JPanel textPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
            textPanel.setBackground(new Color(45, 45, 45));
            textPanel.setMaximumSize(new Dimension(270, 28));
            textPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton textBtn = createStyledButton("Написать (T)");
            textBtn.setPreferredSize(new Dimension(110, 25));
            textBtn.addActionListener(e -> canvas.setCurrentTool(PixelCanvas.TOOL_TEXT));

            JLabel textSizeLabel = new JLabel("Усл.ед:");
            textSizeLabel.setForeground(Color.LIGHT_GRAY);
            textSizeLabel.setFont(new Font("Arial", Font.PLAIN, 12));

            JSpinner textSizeSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 80, 1));
            textSizeSpinner.setPreferredSize(new Dimension(50, 25));
            textSizeSpinner.addChangeListener(e -> {
                int unit = (Integer) textSizeSpinner.getValue();
                int actualPixels = 12 + Math.round((unit - 1) * (88f / 79f));
                canvas.setTextSize(actualPixels);
            });
            canvas.setTextSize(12 + Math.round((1 - 1) * (88f / 79f))); 

            JFormattedTextField tfText = ((JSpinner.DefaultEditor) textSizeSpinner.getEditor()).getTextField();
            tfText.setEditable(false);
            tfText.setFocusable(false);

            tfText.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        tfText.setEditable(true);
                        tfText.setFocusable(true);
                        tfText.requestFocusInWindow();
                        tfText.selectAll();
                    }
                }
            });

            tfText.addActionListener(e -> {
                try {
                    textSizeSpinner.commitEdit();
                } catch (Exception ignored) {} 
                tfText.setText(String.valueOf(textSizeSpinner.getValue()));
                tfText.setEditable(false);
                tfText.setFocusable(false);
                canvas.requestFocusInWindow();
            });
            tfText.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    try { textSizeSpinner.commitEdit(); } catch (Exception ignored) {}
                    tfText.setText(String.valueOf(textSizeSpinner.getValue()));
                    tfText.setEditable(false);
                    tfText.setFocusable(false);
                }
            });

            textPanel.add(textBtn);
            textPanel.add(textSizeLabel);
            textPanel.add(textSizeSpinner);

            toolsPanel.add(textPanel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            // 5. РАЗМЕР КИСТИ
            JPanel brushSizePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
            brushSizePanel.setBackground(new Color(45, 45, 45));
            brushSizePanel.setMaximumSize(new Dimension(220, 28));
            brushSizePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            JLabel brushSizeLabel = new JLabel("Кисть:");
            brushSizeLabel.setForeground(Color.LIGHT_GRAY);
            brushSizeLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            
            JSpinner brushSizeSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 30, 1));
            brushSizeSpinner.setPreferredSize(new Dimension(50, 25));
            brushSizeSpinner.addChangeListener(e -> canvas.setBrushSize((Integer) brushSizeSpinner.getValue()));
            canvas.setBrushSize(2); 
            
            JFormattedTextField tf = ((JSpinner.DefaultEditor) brushSizeSpinner.getEditor()).getTextField();
            tf.setEditable(false);
            tf.setFocusable(false);

            tf.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2) {
                        tf.setEditable(true);
                        tf.setFocusable(true);
                        tf.requestFocusInWindow();
                        tf.selectAll();
                    }
                }
            });

            tf.addActionListener(e -> {
                try {
                    brushSizeSpinner.commitEdit();
                } catch (Exception ignored) {} 
                tf.setText(String.valueOf(brushSizeSpinner.getValue()));
                tf.setEditable(false);
                tf.setFocusable(false);
                canvas.requestFocusInWindow();
            });
            tf.addFocusListener(new FocusAdapter() {
                @Override
                public void focusLost(FocusEvent e) {
                    try { brushSizeSpinner.commitEdit(); } catch (Exception ignored) {}
                    tf.setText(String.valueOf(brushSizeSpinner.getValue()));
                    tf.setEditable(false);
                    tf.setFocusable(false);
                }
            });
            
            brushSizePanel.add(brushSizeLabel);
            brushSizePanel.add(brushSizeSpinner);
            toolsPanel.add(brushSizePanel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 15)));

            // 6. УЗОРЫ
            JCheckBox addScatterCheck = new JCheckBox("Узоры (+, -, *)");
            addScatterCheck.setSelected(true); 
            addScatterCheck.setBackground(new Color(45, 45, 45));
            addScatterCheck.setForeground(Color.WHITE);
            addScatterCheck.setFocusPainted(false);
            addScatterCheck.setAlignmentX(Component.CENTER_ALIGNMENT);
            addScatterCheck.addActionListener(e -> canvas.setAddScatterPatterns(addScatterCheck.isSelected()));
            toolsPanel.add(addScatterCheck);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

            // 7. БИБЛИОТЕКА
            JLabel libLabel = new JLabel("БИБЛИОТЕКА");
            libLabel.setForeground(Color.LIGHT_GRAY);
            libLabel.setFont(new Font("Arial", Font.BOLD, 12));
            libLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            toolsPanel.add(libLabel);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

            String[] iconFiles = getResourceImages();
            JComboBox<String> iconSelector = new JComboBox<>(iconFiles);
            iconSelector.setMaximumSize(new Dimension(270, 25));
            iconSelector.setAlignmentX(Component.CENTER_ALIGNMENT);
            toolsPanel.add(iconSelector);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

            JPanel libButtons = new JPanel(new GridLayout(2, 2, 5, 5));
            libButtons.setBackground(new Color(45, 45, 45));
            libButtons.setMaximumSize(new Dimension(270, 65));
            libButtons.setAlignmentX(Component.CENTER_ALIGNMENT); 

            JButton loadIconBtn = createStyledButton("Из папки");
            loadIconBtn.addActionListener(e -> {
                String selected = (String) iconSelector.getSelectedItem();
                if (selected != null) canvas.loadImageFromResources(selected);
            });

            JButton loadCustomBtn = createStyledButton("С ПК");
            loadCustomBtn.addActionListener(e -> {
                FileDialog fd = new FileDialog(frame, "Выбери картинку", FileDialog.LOAD);
                fd.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".png"));
                fd.setVisible(true);
                String file = fd.getFile();
                if (file != null) {
                    canvas.loadImageFromFile(new File(fd.getDirectory(), file));
                }
            });

            JButton openLibFolderBtn = createStyledButton("Открыть библ.");
            openLibFolderBtn.addActionListener(e -> {
                try {
                    File dir = new File("images");
                    if (!dir.exists()) dir.mkdirs();
                    Desktop.getDesktop().open(dir);
                } catch (Exception ex) { JOptionPane.showMessageDialog(frame, "Ошибка открытия."); }
            });

            JButton saveBtn = createStyledButton("Экспорт");
            saveBtn.addActionListener(e -> {
                FileDialog fd = new FileDialog(frame, "Сохранить иконку", FileDialog.SAVE);
                fd.setFile("my_icon.png");
                fd.setDirectory(lastSavePath);
                fd.setVisible(true);
                
                String file = fd.getFile();
                if (file != null) {
                    if (!file.toLowerCase().endsWith(".png")) file += ".png";
                    lastSavePath = fd.getDirectory(); 
                    if (!canvas.saveToFile(fd.getDirectory(), file)) {
                        JOptionPane.showMessageDialog(frame, "Ошибка сохранения!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            libButtons.add(loadIconBtn);
            libButtons.add(loadCustomBtn);
            libButtons.add(openLibFolderBtn);
            libButtons.add(saveBtn);
            
            toolsPanel.add(libButtons);
            toolsPanel.add(Box.createRigidArea(new Dimension(0, 5)));

            JButton saveToLibBtn = createStyledButton("★ Сохранить в библиотеку");
            saveToLibBtn.setMaximumSize(new Dimension(270, 25)); 
            saveToLibBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
            saveToLibBtn.setBackground(new Color(100, 150, 100)); 
            saveToLibBtn.addActionListener(e -> {
                String fileName = (String) JOptionPane.showInputDialog(
                        frame, "Имя иконки для библиотеки (без .png):",
                        "Добавление в библиотеку", JOptionPane.PLAIN_MESSAGE,
                        null, null, "new_icon"
                );
                if (fileName != null && !fileName.trim().isEmpty()) {
                    if (canvas.saveToLibrary(fileName.trim())) {
                        iconSelector.setModel(new DefaultComboBoxModel<>(getResourceImages()));
                        JOptionPane.showMessageDialog(frame, "Сохранено в библиотеку!");
                    } else {
                        JOptionPane.showMessageDialog(frame, "Ошибка сохранения!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            toolsPanel.add(saveToLibBtn);

            toolsPanel.add(Box.createVerticalGlue()); 

            mainPanel.add(toolsPanel, BorderLayout.WEST);

            JPanel canvasWrapper = new JPanel(new GridBagLayout());
            canvasWrapper.setBackground(new Color(35, 35, 35));
            canvasWrapper.add(canvas);
            mainPanel.add(canvasWrapper, BorderLayout.CENTER);

            frame.add(mainPanel);
            frame.setVisible(true);
            
            SwingUtilities.invokeLater(canvas::requestFocusInWindow);
        });
    }

    private static JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70, 70, 70));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.PLAIN, 11));
        btn.setMargin(new Insets(2, 0, 2, 0)); 
        return btn;
    }

    private static BufferedImage createAppIcon() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(new Color(45, 45, 45)); g2d.fillRect(0, 0, 32, 32);
        g2d.setColor(new Color(0, 255, 255)); g2d.fillRect(8, 8, 16, 16);
        g2d.setColor(Color.BLACK); g2d.fillRect(12, 12, 8, 8);
        g2d.dispose(); return img;
    }

    private static String[] getResourceImages() {
        File folder = new File("images");
        if (!folder.exists()) folder.mkdirs();
        File[] listOfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".png"));
        if (listOfFiles != null && listOfFiles.length > 0) {
            String[] names = new String[listOfFiles.length];
            for (int i = 0; i < listOfFiles.length; i++) names[i] = listOfFiles[i].getName();
            return names;
        }
        return new String[]{"Иконки не найдены"};
    }

    static class PixelCanvas extends JPanel {
        private int GRID_SIZE = 128; // 128 ПО УМОЛЧАНИЮ
        private int PIXEL_SIZE = 4;
        private Color[][] pixels;
        private int brushSize = 2;
        private int textSize = 12; 

        private Stack<Color[][]> undoStack = new Stack<>();
        private Stack<Color[][]> redoStack = new Stack<>();

        public static final int TOOL_BRUSH = 0;
        public static final int TOOL_ERASER = 1;
        public static final int TOOL_FILL = 2;
        public static final int TOOL_PIPETTE = 3;
        public static final int TOOL_LINE = 4; 
        public static final int TOOL_RECT = 5; 
        public static final int TOOL_CIRCLE = 6; 
        public static final int TOOL_TEXT = 7; 

        private Color currentColor = Color.WHITE;
        private int currentTool = TOOL_BRUSH;
        private boolean addScatterPatterns = true;
        private Consumer<Color> colorChangeListener;

        private int startX = -1, startY = -1;
        private int endX = -1, endY = -1;
        private boolean isDrawingShape = false;

        public Color getCurrentColor() { return currentColor; }
        
        public void setColorChangeListener(Consumer<Color> listener) {
            this.colorChangeListener = listener;
        }

        public void setCurrentColor(Color color) { 
            this.currentColor = color; 
            if (colorChangeListener != null) colorChangeListener.accept(color);
        }
        
        public void setCurrentTool(int tool) { 
            this.currentTool = tool; 
            updateCursor();
            requestFocusInWindow();
        }
        
        public void setBrushSize(int size) {
            this.brushSize = size;
        }

        public void setTextSize(int size) {
            this.textSize = size;
        }

        public void setAddScatterPatterns(boolean add) { this.addScatterPatterns = add; }

        public void setGridSize(int newSize) {
            GRID_SIZE = newSize;
            PIXEL_SIZE = 512 / GRID_SIZE;
            if (PIXEL_SIZE < 1) PIXEL_SIZE = 1;
            
            pixels = new Color[GRID_SIZE][GRID_SIZE];
            undoStack.clear();
            redoStack.clear();
            isDrawingShape = false;
            
            setPreferredSize(new Dimension(GRID_SIZE * PIXEL_SIZE, GRID_SIZE * PIXEL_SIZE));
            revalidate();
            repaint();
        }

        public void clearCanvas() { saveState(); pixels = new Color[GRID_SIZE][GRID_SIZE]; repaint(); }

        private void saveState() {
            Color[][] copy = new Color[GRID_SIZE][GRID_SIZE];
            for (int i = 0; i < GRID_SIZE; i++) System.arraycopy(pixels[i], 0, copy[i], 0, GRID_SIZE);
            undoStack.push(copy);
            redoStack.clear();
        }

        private void undo() {
            if (!undoStack.isEmpty()) {
                Color[][] currentCopy = new Color[GRID_SIZE][GRID_SIZE];
                for (int i = 0; i < GRID_SIZE; i++) System.arraycopy(pixels[i], 0, currentCopy[i], 0, GRID_SIZE);
                redoStack.push(currentCopy);
                pixels = undoStack.pop();
                repaint();
            }
        }

        private void redo() {
            if (!redoStack.isEmpty()) {
                Color[][] currentCopy = new Color[GRID_SIZE][GRID_SIZE];
                for (int i = 0; i < GRID_SIZE; i++) System.arraycopy(pixels[i], 0, currentCopy[i], 0, GRID_SIZE);
                undoStack.push(currentCopy);
                pixels = redoStack.pop();
                repaint();
            }
        }

        private void updateCursor() {
            if (currentTool == TOOL_BRUSH) setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            else if (currentTool == TOOL_ERASER) setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            else if (currentTool == TOOL_FILL) setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            else if (currentTool == TOOL_PIPETTE) setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
            else if (currentTool == TOOL_TEXT) setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
            else setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        }

        public void generateMegaRandomIcon() {
            saveState();
            pixels = new Color[GRID_SIZE][GRID_SIZE]; 
            boolean[][] occupied = new boolean[GRID_SIZE][GRID_SIZE]; 
            Random rand = new Random();
            float scale = GRID_SIZE / 16.0f;
            float baseHue = rand.nextFloat();
            float saturation = 0.5f + rand.nextFloat() * 0.5f;
            Color shadow = Color.getHSBColor(baseHue, saturation, 0.3f);
            Color base = Color.getHSBColor(baseHue, saturation, 0.6f);
            Color highlight = Color.getHSBColor(baseHue, saturation, 0.9f);
            float contrastHue = (baseHue + 0.5f) % 1.0f;
            Color overlayColor = Color.getHSBColor(contrastHue, 0.8f, 0.9f);
            int baseShape = rand.nextInt(20);
            int baseOverlayType = rand.nextInt(5);
            for (int x = 0; x < GRID_SIZE; x++) {
                for (int y = 0; y < GRID_SIZE; y++) {
                    if (isInsideBaseShape(x, y, baseShape, scale)) {
                        Color drawColor;
                        if (x + y < GRID_SIZE * 0.8) drawColor = addNoise(highlight, rand, 15);
                        else if (x + y > GRID_SIZE * 1.2) drawColor = addNoise(shadow, rand, 15);
                        else drawColor = addNoise(base, rand, 20);
                        if (isInsideOverlay(x, y, baseOverlayType, rand, scale)) drawColor = addNoise(overlayColor, rand, 10);
                        pixels[x][y] = drawColor;
                        occupied[x][y] = true; 
                    }
                }
            }
            if (!addScatterPatterns) { repaint(); return; }
            int numScatterColors = rand.nextInt(3) + 1;
            Color[] scatterPalette = new Color[numScatterColors];
            for (int i = 0; i < numScatterColors; i++) {
                float scatterHue = (baseHue + 0.3f + rand.nextFloat() * 0.4f) % 1.0f;
                scatterPalette[i] = Color.getHSBColor(scatterHue, 0.9f, 1.0f);
            }
            int targetScatterShapes = rand.nextInt(4) + 3;
            int placedShapes = 0;
            int attempts = 0;
            int s = Math.max(1, (int)scale); 
            int[][][] patterns = {
                {{0,0}, {-s,0}, {s,0}, {0,-s}, {0,s}}, 
                {{-s*2,0}, {-s,0}, {0,0}, {s,0}, {s*2,0}}, 
                {{0,0}, {-s,-s}, {s,-s}, {-s,s}, {s,s}} 
            };
            while (placedShapes < targetScatterShapes && attempts < 300) {
                attempts++;
                int cx = rand.nextInt(GRID_SIZE);
                int cy = rand.nextInt(GRID_SIZE);
                int[][] pattern = patterns[rand.nextInt(patterns.length)];
                Color c = scatterPalette[rand.nextInt(numScatterColors)];
                boolean canPlace = true;
                for (int[] offset : pattern) {
                    int nx = cx + offset[0];
                    int ny = cy + offset[1];
                    if (nx < 0 || nx >= GRID_SIZE || ny < 0 || ny >= GRID_SIZE || occupied[nx][ny]) { canPlace = false; break; }
                    for (int dx = -s; dx <= s; dx+=s) {
                        for (int dy = -s; dy <= s; dy+=s) {
                            int checkX = nx + dx;
                            int checkY = ny + dy;
                            if (checkX >= 0 && checkX < GRID_SIZE && checkY >= 0 && checkY < GRID_SIZE) {
                                if (occupied[checkX][checkY]) { canPlace = false; break; }
                            }
                        }
                        if (!canPlace) break;
                    }
                    if (!canPlace) break;
                }
                if (canPlace) {
                    for (int[] offset : pattern) {
                        int nx = cx + offset[0];
                        int ny = cy + offset[1];
                        pixels[nx][ny] = addNoise(c, rand, 5);
                        occupied[nx][ny] = true;
                    }
                    placedShapes++;
                }
            }
            repaint();
        }
        private boolean isInsideOverlay(int x, int y, int type, Random rand, float scale) {
            int cx = GRID_SIZE/2, cy = GRID_SIZE/2;
            int s1 = (int)(1*scale), s3 = (int)(3*scale), s15 = GRID_SIZE-1;
            switch (type) {
                case 0: return false;
                case 1: return (Math.abs(x-cx) <= s1 && Math.abs(y-cy) <= s3) || (Math.abs(y-cy) <= s1 && Math.abs(x-cx) <= s3);
                case 2: return Math.abs((x-cx) - (y-cy)) <= s1 || Math.abs((x-cx) + (y-cy)) <= s1;
                case 3: return rand.nextInt(100) < 20;
                case 4: return x == 0 || x == s15 || y == 0 || y == s15;
                default: return false;
            }
        }
        private Color addNoise(Color baseColor, Random rand, int power) {
            int r = clamp(baseColor.getRed() + rand.nextInt(power*2) - power);
            int g = clamp(baseColor.getGreen() + rand.nextInt(power*2) - power);
            int b = clamp(baseColor.getBlue() + rand.nextInt(power*2) - power);
            return new Color(r, g, b);
        }
        private int clamp(int val) { return Math.max(0, Math.min(255, val)); }
        private boolean isInsideBaseShape(int x, int y, int type, float scale) {
            int cx = GRID_SIZE/2, cy = GRID_SIZE/2;
            int s = (int)scale;
            switch (type) {
                case 0: return Math.abs(x-cx) + Math.abs(y-cy) <= 7*s;
                case 1: return (x-cx)*(x-cx) + (y-cy)*(y-cy) <= 36*s*s;
                case 2: return x >= 2*s && x <= GRID_SIZE-3*s && y >= 2*s && y <= GRID_SIZE-3*s;
                case 3: return Math.abs(x-cx) <= 2*s || Math.abs(y-cy) <= 2*s;
                case 4: return Math.abs(x-cx) == Math.abs(y-cy);
                case 5: return y >= 2*s && Math.abs(x-cx) <= (y-s)/2;
                case 6: return ((x-5*s)*(x-5*s) + (y-6*s)*(y-6*s) <= 10*s*s || (x-11*s)*(x-11*s) + (y-6*s)*(y-6*s) <= 10*s*s) && y < 13*s;
                case 7: return y <= 5*s ? Math.abs(x-cx) <= y : Math.abs(x-cx) <= 5*s - (y-5*s);
                case 8: return x >= 3*s && x <= GRID_SIZE-4*s && y >= 2*s && y <= GRID_SIZE-3*s;
                case 9: return x == cx || (y > 10*s && Math.abs(x-cx) <= 3*s);
                case 10: return Math.abs(x-cx) <= 4*s && Math.abs(y-cy) <= 4*s && (x+y)%(2*s)==0;
                case 11: return y < GRID_SIZE-2*s && x > s && x < GRID_SIZE-2*s && (x == 2*s || x == GRID_SIZE-3*s || y == 2*s || y == GRID_SIZE-3*s);
                case 12: return (Math.abs(x-cx) + Math.abs(y-cy) >= 5*s) && (Math.abs(x-cx) + Math.abs(y-cy) <= 7*s);
                case 13: return x > 4*s && x < 11*s && y > 3*s && y < 12*s;
                case 14: return x > 5*s && x < 10*s && y > s && y < 14*s;
                case 15: return (x > 2*s && x < 13*s) && (y >= 6*s && y <= 9*s);
                case 16: return x + y >= 8*s && x + y <= 16*s && x - y <= 8*s && x - y >= -8*s;
                case 17: return (x >= 2*s && x <= 5*s && y >= 2*s && y <= 5*s) || (x >= 10*s && x <= 13*s && y >= 10*s && y <= 13*s);
                case 18: return x >= 3*s && x <= 12*s && y >= 3*s && y <= 12*s && (x+y)%(3*s)==0;
                case 19: return (x+y)%(4*s) != 0;
                default: return true;
            }
        }

        public void loadImageFromResources(String fileName) {
            saveState();
            try {
                File file = new File("images", fileName);
                if (file.exists()) {
                    readImageToPixels(ImageIO.read(file));
                }
            } catch (Exception e) { e.printStackTrace(); }
        }

        public void loadImageFromFile(File file) {
            saveState();
            try {
                readImageToPixels(ImageIO.read(file));
            } catch (Exception e) { e.printStackTrace(); }
        }

        private void readImageToPixels(BufferedImage img) {
            if (img == null) return;
            pixels = new Color[GRID_SIZE][GRID_SIZE];
            for (int x = 0; x < GRID_SIZE; x++) {
                for (int y = 0; y < GRID_SIZE; y++) {
                    int px = (int)((double)x / GRID_SIZE * img.getWidth());
                    int py = (int)((double)y / GRID_SIZE * img.getHeight());
                    if (px >= img.getWidth()) px = img.getWidth() - 1;
                    if (py >= img.getHeight()) py = img.getHeight() - 1;
                    int rgba = img.getRGB(px, py);
                    if (((rgba >> 24) & 0xff) > 0) pixels[x][y] = new Color(rgba, true);
                    else pixels[x][y] = null;
                }
            }
            repaint();
        }

        public boolean saveToFile(String directory, String fileName) {
            try {
                BufferedImage image = new BufferedImage(GRID_SIZE, GRID_SIZE, BufferedImage.TYPE_INT_ARGB);
                for (int x = 0; x < GRID_SIZE; x++) {
                    for (int y = 0; y < GRID_SIZE; y++) {
                        if (pixels[x][y] != null) image.setRGB(x, y, pixels[x][y].getRGB());
                        else image.setRGB(x, y, 0x00000000);
                    }
                }
                File dir = new File(directory);
                if (!dir.exists()) dir.mkdirs();
                ImageIO.write(image, "png", new File(dir, fileName));
                return true;
            } catch (Exception ex) { return false; }
        }

        public boolean saveToLibrary(String fileName) {
            try {
                BufferedImage image = new BufferedImage(GRID_SIZE, GRID_SIZE, BufferedImage.TYPE_INT_ARGB);
                for (int x = 0; x < GRID_SIZE; x++) {
                    for (int y = 0; y < GRID_SIZE; y++) {
                        if (pixels[x][y] != null) image.setRGB(x, y, pixels[x][y].getRGB());
                        else image.setRGB(x, y, 0x00000000);
                    }
                }
                File dir = new File("images");
                if (!dir.exists()) dir.mkdirs();
                ImageIO.write(image, "png", new File(dir, fileName + ".png"));
                return true;
            } catch (Exception ex) { return false; }
        }

        public PixelCanvas() {
            setBackground(new Color(35, 35, 35));
            setGridSize(128); // Default 128
            setFocusable(true);

            InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = getActionMap();
            
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo");
            am.put("undo", new AbstractAction() { public void actionPerformed(ActionEvent e) { undo(); } });

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), "redo");
            am.put("redo", new AbstractAction() { public void actionPerformed(ActionEvent e) { redo(); } });

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_B, 0), "brush");
            am.put("brush", new AbstractAction() { public void actionPerformed(ActionEvent e) { setCurrentTool(TOOL_BRUSH); } });
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_E, 0), "eraser");
            am.put("eraser", new AbstractAction() { public void actionPerformed(ActionEvent e) { setCurrentTool(TOOL_ERASER); } });
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F, 0), "fill");
            am.put("fill", new AbstractAction() { public void actionPerformed(ActionEvent e) { setCurrentTool(TOOL_FILL); } });
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_I, 0), "pipette");
            am.put("pipette", new AbstractAction() { public void actionPerformed(ActionEvent e) { setCurrentTool(TOOL_PIPETTE); } });
            
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_L, 0), "line");
            am.put("line", new AbstractAction() { public void actionPerformed(ActionEvent e) { setCurrentTool(TOOL_LINE); } });
            
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "rect");
            am.put("rect", new AbstractAction() { public void actionPerformed(ActionEvent e) { setCurrentTool(TOOL_RECT); } });
            
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_O, 0), "circle");
            am.put("circle", new AbstractAction() { public void actionPerformed(ActionEvent e) { setCurrentTool(TOOL_CIRCLE); } });

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_T, 0), "text");
            am.put("text", new AbstractAction() { public void actionPerformed(ActionEvent e) { setCurrentTool(TOOL_TEXT); } });

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, 0), "clear");
            am.put("clear", new AbstractAction() { public void actionPerformed(ActionEvent e) { clearCanvas(); } });
            
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "random");
            am.put("random", new AbstractAction() { public void actionPerformed(ActionEvent e) { generateMegaRandomIcon(); } });

            MouseAdapter mouseAdapter = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) { 
                    requestFocusInWindow();
                    int x = e.getX() / PIXEL_SIZE;
                    int y = e.getY() / PIXEL_SIZE;

                    if (currentTool == TOOL_TEXT) {
                        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(PixelCanvas.this), "Введи текст", true);
                        dialog.setLayout(new BorderLayout());
                        
                        JTextArea ta = new JTextArea(5, 25);
                        ta.setLineWrap(true);
                        ta.setWrapStyleWord(true);
                        JScrollPane scrollPane = new JScrollPane(ta);
                        dialog.add(scrollPane, BorderLayout.CENTER);

                        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                        
                        // РИСУЕМ СТРЕЛКУ ГРАФИКОЙ
                        Icon downArrow = new Icon() {
                            @Override
                            public void paintIcon(Component c, Graphics g, int x, int y) {
                                Graphics2D g2 = (Graphics2D) g.create();
                                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                                g2.setColor(Color.BLACK);
                                int[] xPoints = {x + 3, x + 13, x + 8};
                                int[] yPoints = {y + 6, y + 6, y + 12};
                                g2.fillPolygon(xPoints, yPoints, 3);
                                g2.fillRect(x + 7, y + 2, 3, 6); 
                                g2.dispose();
                            }
                            @Override
                            public int getIconWidth() { return 16; }
                            @Override
                            public int getIconHeight() { return 16; }
                        };

                        JButton newLineBtn = new JButton(downArrow);
                        newLineBtn.setPreferredSize(new Dimension(40, 25));
                        newLineBtn.addActionListener(ev -> { ta.append("\n"); ta.requestFocusInWindow(); });
                        
                        JButton okBtn = new JButton("Готово");
                        btnPanel.add(newLineBtn);
                        btnPanel.add(okBtn);
                        dialog.add(btnPanel, BorderLayout.SOUTH);

                        ta.addKeyListener(new KeyAdapter() {
                            @Override
                            public void keyPressed(KeyEvent e) {
                                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                                    e.consume();
                                    okBtn.doClick();
                                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                                    e.consume();
                                    ta.append("\n");
                                }
                            }
                        });

                        okBtn.addActionListener(ev -> dialog.dispose());

                        dialog.pack();
                        dialog.setLocationRelativeTo(PixelCanvas.this);
                        SwingUtilities.invokeLater(ta::requestFocusInWindow);
                        dialog.setVisible(true);

                        String text = ta.getText();
                        if (text != null && !text.trim().isEmpty()) {
                            saveState();
                            drawTextToPixels(text, x, y);
                            repaint();
                        }
                        return;
                    }
                    
                    if (currentTool >= TOOL_LINE && currentTool < TOOL_TEXT) { 
                        saveState();
                        startX = x;
                        startY = y;
                        endX = x;
                        endY = y;
                        isDrawingShape = true;
                    } else if (currentTool < TOOL_LINE) {
                        saveState(); 
                        drawPixel(e); 
                    }
                }
                
                @Override
                public void mouseDragged(MouseEvent e) { 
                    if (isDrawingShape && currentTool >= TOOL_LINE && currentTool < TOOL_TEXT) {
                        endX = e.getX() / PIXEL_SIZE;
                        endY = e.getY() / PIXEL_SIZE;
                        repaint();
                    } else if (currentTool < TOOL_LINE && currentTool != TOOL_FILL && currentTool != TOOL_PIPETTE) {
                        drawPixel(e);
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (isDrawingShape && currentTool >= TOOL_LINE && currentTool < TOOL_TEXT) {
                        isDrawingShape = false;
                        endX = e.getX() / PIXEL_SIZE;
                        endY = e.getY() / PIXEL_SIZE;
                        drawShapeToPixels(currentTool, startX, startY, endX, endY);
                        repaint();
                    }
                }
            };
            addMouseListener(mouseAdapter);
            addMouseMotionListener(mouseAdapter);
            updateCursor();
        }

        private void drawShapeToPixels(int tool, int x0, int y0, int x1, int y1) {
            BufferedImage temp = new BufferedImage(GRID_SIZE, GRID_SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = temp.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF); 
            g2.setColor(currentColor);
            g2.setStroke(new BasicStroke(brushSize)); 

            int minX = Math.min(x0, x1);
            int minY = Math.min(y0, y1);
            int width = Math.abs(x1 - x0);
            int height = Math.abs(y1 - y0);

            if (tool == TOOL_LINE) {
                g2.drawLine(x0, y0, x1, y1);
            } else if (tool == TOOL_RECT) {
                g2.drawRect(minX, minY, width, height);
            } else if (tool == TOOL_CIRCLE) {
                g2.drawOval(minX, minY, width, height);
            }
            g2.dispose();

            for (int x = 0; x < GRID_SIZE; x++) {
                for (int y = 0; y < GRID_SIZE; y++) {
                    if ((temp.getRGB(x, y) >> 24) != 0) { 
                        pixels[x][y] = currentColor;
                    }
                }
            }
        }

        private void drawTextToPixels(String text, int startX, int startY) {
            BufferedImage temp = new BufferedImage(GRID_SIZE, GRID_SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = temp.createGraphics();
            
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            
            g2.setColor(currentColor);
            g2.setFont(new Font("Monospaced", Font.BOLD, textSize)); 

            FontMetrics fm = g2.getFontMetrics();
            
            String[] lines = text.split("\n");
            int currentY = startY;
            
            // ОТСТУП УМЕНЬШЕН ДО 1%
            int letterSpacing = Math.max(1, (int)(textSize * 0.01)); 
            int lineSpacing = Math.max(2, (int)(textSize * 0.20)); 

            for (String line : lines) {
                int currentX = startX;
                for (int i = 0; i < line.length(); i++) {
                    char c = line.charAt(i);
                    g2.drawString(String.valueOf(c), currentX, currentY);
                    currentX += fm.charWidth(c) + letterSpacing;
                }
                currentY += fm.getAscent() + lineSpacing; 
            }
            
            g2.dispose();

            for (int x = 0; x < GRID_SIZE; x++) {
                for (int y = 0; y < GRID_SIZE; y++) {
                    if ((temp.getRGB(x, y) >> 24) != 0) { 
                        pixels[x][y] = currentColor;
                    }
                }
            }
        }

        private void drawPixel(MouseEvent e) {
            int x = e.getX() / PIXEL_SIZE;
            int y = e.getY() / PIXEL_SIZE;
            if (x >= 0 && x < GRID_SIZE && y >= 0 && y < GRID_SIZE) {
                if (currentTool == TOOL_BRUSH || currentTool == TOOL_ERASER) {
                    Color colorToDraw = (currentTool == TOOL_BRUSH) ? currentColor : null;
                    int half = brushSize / 2;
                    
                    for (int dx = -half; dx <= half; dx++) {
                        for (int dy = -half; dy <= half; dy++) {
                            int nx = x + dx;
                            int ny = y + dy;
                            if (nx >= 0 && nx < GRID_SIZE && ny >= 0 && ny < GRID_SIZE) {
                                pixels[nx][ny] = colorToDraw;
                            }
                        }
                    }
                    repaint();
                }
                else if (currentTool == TOOL_FILL) {
                    floodFill(x, y, pixels[x][y]);
                    repaint();
                }
                else if (currentTool == TOOL_PIPETTE) {
                    Color picked = pixels[x][y];
                    if (picked != null) setCurrentColor(picked); 
                }
            }
        }

        private void floodFill(int startX, int startY, Color targetColor) {
            if (targetColor == currentColor) return;
            Queue<Point> queue = new ArrayDeque<>();
            queue.add(new Point(startX, startY));
            while (!queue.isEmpty()) {
                Point p = queue.poll();
                if (p.x < 0 || p.x >= GRID_SIZE || p.y < 0 || p.y >= GRID_SIZE) continue;
                if (pixels[p.x][p.y] != targetColor) continue;
                pixels[p.x][p.y] = currentColor;
                queue.add(new Point(p.x + 1, p.y));
                queue.add(new Point(p.x - 1, p.y));
                queue.add(new Point(p.x, p.y + 1));
                queue.add(new Point(p.x, p.y - 1));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            int checkerSize = Math.max(1, GRID_SIZE / 16); 
            for (int x = 0; x < GRID_SIZE; x += checkerSize) {
                for (int y = 0; y < GRID_SIZE; y += checkerSize) {
                    if ((x / checkerSize + y / checkerSize) % 2 == 0) {
                        g2d.setColor(new Color(60, 60, 60));
                    } else {
                        g2d.setColor(new Color(40, 40, 40));
                    }
                    g2d.fillRect(x * PIXEL_SIZE, y * PIXEL_SIZE, checkerSize * PIXEL_SIZE, checkerSize * PIXEL_SIZE);
                }
            }
            
            for (int x = 0; x < GRID_SIZE; x++) {
                for (int y = 0; y < GRID_SIZE; y++) {
                    if (pixels[x][y] != null) {
                        g2d.setColor(pixels[x][y]);
                        g2d.fillRect(x * PIXEL_SIZE, y * PIXEL_SIZE, PIXEL_SIZE, PIXEL_SIZE);
                    }
                }
            }
            
            if (isDrawingShape) {
                g2d.setColor(new Color(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), 150));
                g2d.setStroke(new BasicStroke(brushSize * PIXEL_SIZE)); 
                
                int minX = Math.min(startX, endX) * PIXEL_SIZE;
                int minY = Math.min(startY, endY) * PIXEL_SIZE;
                int width = Math.abs(endX - startX) * PIXEL_SIZE;
                int height = Math.abs(endY - startY) * PIXEL_SIZE;
                
                if (currentTool == TOOL_LINE) {
                    g2d.drawLine(startX * PIXEL_SIZE + PIXEL_SIZE/2, startY * PIXEL_SIZE + PIXEL_SIZE/2, 
                                 endX * PIXEL_SIZE + PIXEL_SIZE/2, endY * PIXEL_SIZE + PIXEL_SIZE/2);
                } else if (currentTool == TOOL_RECT) {
                    g2d.drawRect(minX, minY, width, height);
                } else if (currentTool == TOOL_CIRCLE) {
                    g2d.drawOval(minX, minY, width, height);
                }
            }

            g2d.setStroke(new BasicStroke(1f));
            if (GRID_SIZE <= 128) {
                g2d.setColor(new Color(80, 80, 80, 100));
                for (int i = 0; i <= GRID_SIZE; i++) {
                    g2d.drawLine(i * PIXEL_SIZE, 0, i * PIXEL_SIZE, GRID_SIZE * PIXEL_SIZE);
                    g2d.drawLine(0, i * PIXEL_SIZE, GRID_SIZE * PIXEL_SIZE, i * PIXEL_SIZE);
                }
            }
            
            g2d.setColor(Color.WHITE);
            g2d.drawRect(0, 0, GRID_SIZE * PIXEL_SIZE - 1, GRID_SIZE * PIXEL_SIZE - 1);
        }
    }
}