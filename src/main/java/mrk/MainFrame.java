package mrk;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.awt.Desktop;
import java.io.IOException;

public class MainFrame extends JFrame {
    private JTextField projectFolderField;
    private JTextField outputFileField;
    private JTextArea logArea;
    private JProgressBar progressBar;
    private JButton startButton;
    private JCheckBox javaCheckBox, xmlCheckBox, propertiesCheckBox, jsonCheckBox, yamlCheckBox, sqlCheckBox, txtCheckBox, mdCheckBox, htmlCheckBox, cssCheckBox;
    private JCheckBox jsCheckBox, cCheckBox, cppCheckBox, pyCheckBox;
    private JCheckBox excludeGitCheckBox, excludeTargetCheckBox, excludeNodeModulesCheckBox, excludeBuildCheckBox;

    public MainFrame() {
        initializeUI();
        setupEventHandlers();
    }

    private void initializeUI() {
        setTitle("Code Collector - Сборщик исходного кода");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null); // Центрируем окно
        setIconImage(createAppIcon());

        // Главная панель
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Добавляем компоненты
        mainPanel.add(createInputPanel(), BorderLayout.NORTH);
        mainPanel.add(createFileTypesPanel(), BorderLayout.CENTER);
        mainPanel.add(createLogPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    private Image createAppIcon() {
        // Создаем простую иконку
        ImageIcon icon = new ImageIcon(createColorIcon(Color.BLUE, 32, 32).getImage());
        return icon.getImage();
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Настройки сбора"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Папка проекта
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Папка проекта:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        projectFolderField = new JTextField();
        panel.add(projectFolderField, gbc);

        gbc.gridx = 2; gbc.gridy = 0;
        gbc.weightx = 0.0;
        JButton browseProjectBtn = new JButton("Обзор...");
        browseProjectBtn.addActionListener(e -> browseProjectFolder());
        panel.add(browseProjectBtn, gbc);

        // Выходной файл
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Выходной файл:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1.0;
        outputFileField = new JTextField();
        panel.add(outputFileField, gbc);

        gbc.gridx = 2; gbc.gridy = 1;
        gbc.weightx = 0.0;
        JButton browseOutputBtn = new JButton("Обзор...");
        browseOutputBtn.addActionListener(e -> browseOutputFile());
        panel.add(browseOutputBtn, gbc);

        // Кнопка запуска
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 3;
        startButton = new JButton("Начать сбор кода");
        startButton.setBackground(new Color(70, 130, 180));
        startButton.setForeground(Color.WHITE);
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(startButton, gbc);

        // Прогресс-бар
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 3;
        progressBar = new JProgressBar();
        progressBar.setVisible(false);
        panel.add(progressBar, gbc);

        return panel;
    }

    private JPanel createFileTypesPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 0));

        // Типы файлов
        JPanel fileTypesPanel = new JPanel(new GridLayout(0, 2));
        fileTypesPanel.setBorder(BorderFactory.createTitledBorder("Типы файлов для сбора"));

        javaCheckBox = new JCheckBox(".java", true);
        jsCheckBox  = new JCheckBox(".js", true);
        htmlCheckBox  = new JCheckBox(".html", true);
        cssCheckBox  = new JCheckBox(".css", true);
        cCheckBox   = new JCheckBox(".c", true);
        cppCheckBox = new JCheckBox(".cpp", true);
        pyCheckBox  = new JCheckBox(".py", true);

        xmlCheckBox = new JCheckBox(".xml", true);
        propertiesCheckBox = new JCheckBox(".properties", true);
        jsonCheckBox = new JCheckBox(".json", true);
        yamlCheckBox = new JCheckBox(".yaml/.yml", true);
        sqlCheckBox = new JCheckBox(".sql", true);
        txtCheckBox = new JCheckBox(".txt", true);
        mdCheckBox = new JCheckBox(".md", true);

        fileTypesPanel.add(javaCheckBox);
        fileTypesPanel.add(jsCheckBox);
        fileTypesPanel.add(htmlCheckBox);
        fileTypesPanel.add(cssCheckBox);
        fileTypesPanel.add(cCheckBox);
        fileTypesPanel.add(cppCheckBox);
        fileTypesPanel.add(pyCheckBox);

        fileTypesPanel.add(xmlCheckBox);
        fileTypesPanel.add(propertiesCheckBox);
        fileTypesPanel.add(jsonCheckBox);
        fileTypesPanel.add(yamlCheckBox);
        fileTypesPanel.add(sqlCheckBox);
        fileTypesPanel.add(txtCheckBox);
        fileTypesPanel.add(mdCheckBox);

        // Исключаемые папки
        JPanel excludePanel = new JPanel(new GridLayout(0, 1));
        excludePanel.setBorder(BorderFactory.createTitledBorder("Исключить папки"));

        excludeGitCheckBox = new JCheckBox(".git", true);
        excludeTargetCheckBox = new JCheckBox("target", true);
        excludeNodeModulesCheckBox = new JCheckBox("node_modules", true);
        excludeBuildCheckBox = new JCheckBox("build", true);

        excludePanel.add(excludeGitCheckBox);
        excludePanel.add(excludeTargetCheckBox);
        excludePanel.add(excludeNodeModulesCheckBox);
        excludePanel.add(excludeBuildCheckBox);

        panel.add(fileTypesPanel);
        panel.add(excludePanel);

        return panel;
    }

    private JPanel createLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Лог выполнения"));
        panel.setPreferredSize(new Dimension(0, 200));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(240, 240, 240));
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(0, 180));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void setupEventHandlers() {
        startButton.addActionListener(e -> startCodeCollection());

        // Автозаполнение выходного файла
        projectFolderField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                autoFillOutputFile();
            }
        });
    }

    private void autoFillOutputFile() {
        String projectPath = projectFolderField.getText().trim();
        if (!projectPath.isEmpty() && outputFileField.getText().isEmpty()) {
            File projectDir = new File(projectPath);
            String outputPath = projectDir.getParent() + File.separator +
                    projectDir.getName() + "-code-collection.txt";
            outputFileField.setText(outputPath);
        }
    }

    private void browseProjectFolder() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setDialogTitle("Выберите папку с проектом");

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            projectFolderField.setText(chooser.getSelectedFile().getAbsolutePath());
            autoFillOutputFile();
        }
    }

    private void browseOutputFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Сохранить как...");
        chooser.setSelectedFile(new File("code-collection.txt"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }
            outputFileField.setText(file.getAbsolutePath());
        }
    }

    private void startCodeCollection() {
        String projectPath = projectFolderField.getText().trim();
        String outputPath = outputFileField.getText().trim();

        // Валидация
        if (projectPath.isEmpty() || outputPath.isEmpty()) {
            showError("Заполните все поля!");
            return;
        }

        File projectDir = new File(projectPath);
        if (!projectDir.exists() || !projectDir.isDirectory()) {
            showError("Папка проекта не существует!");
            return;
        }

        // Блокируем UI на время выполнения
        setUIEnabled(false);
        progressBar.setVisible(true);
        logArea.setText("");

        // Запускаем в отдельном потоке
        new CollectionWorker(projectPath, outputPath).execute();
    }

    private void setUIEnabled(boolean enabled) {
        javaCheckBox.setEnabled(enabled);
        jsCheckBox.setEnabled(enabled);
        htmlCheckBox.setEnabled(enabled);
        cssCheckBox.setEnabled(enabled);
        cCheckBox.setEnabled(enabled);
        cppCheckBox.setEnabled(enabled);
        pyCheckBox.setEnabled(enabled);

        xmlCheckBox.setEnabled(enabled);
        propertiesCheckBox.setEnabled(enabled);
        jsonCheckBox.setEnabled(enabled);
        yamlCheckBox.setEnabled(enabled);
        sqlCheckBox.setEnabled(enabled);
        txtCheckBox.setEnabled(enabled);
        mdCheckBox.setEnabled(enabled);

        if (enabled) {
            startButton.setText("Начать сбор кода");
        } else {
            startButton.setText("Выполняется...");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    // Класс для фонового выполнения
    private class CollectionWorker extends SwingWorker<Void, String> {
        private final String projectPath;
        private final String outputPath;

        public CollectionWorker(String projectPath, String outputPath) {
            this.projectPath = projectPath;
            this.outputPath = outputPath;
        }

        @Override
        protected Void doInBackground() throws Exception {
            CodeCollector collector = new CodeCollector();

            // Настраиваем сборщик
            if (javaCheckBox.isSelected()) collector.addExtension(".java");
            if (jsCheckBox.isSelected())  collector.addExtension(".js");
            if (htmlCheckBox.isSelected())  collector.addExtension(".html");
            if (cssCheckBox.isSelected())  collector.addExtension(".css");
            if (cCheckBox.isSelected())   collector.addExtension(".c");
            if (cppCheckBox.isSelected()) collector.addExtension(".cpp");
            if (pyCheckBox.isSelected())  collector.addExtension(".py");

            if (xmlCheckBox.isSelected()) collector.addExtension(".xml");
            if (propertiesCheckBox.isSelected()) collector.addExtension(".properties");
            if (jsonCheckBox.isSelected()) collector.addExtension(".json");
            if (yamlCheckBox.isSelected()) {
                collector.addExtension(".yaml");
                collector.addExtension(".yml");
            }
            if (sqlCheckBox.isSelected()) collector.addExtension(".sql");
            if (txtCheckBox.isSelected()) collector.addExtension(".txt");
            if (mdCheckBox.isSelected()) collector.addExtension(".md");

            // Устанавливаем callback для логов
            collector.setLogCallback(message -> publish(message));

            // Запускаем сбор
            collector.collectCode(projectPath, outputPath);

            return null;
        }

        @Override
        protected void process(java.util.List<String> chunks) {
            for (String message : chunks) {
                log(message);
            }
        }

        @Override
        protected void done() {
            setUIEnabled(true);
            progressBar.setVisible(false);

            try {
                get(); // Проверяем на исключения
                log("✓ Сбор кода завершен успешно!");

                String message = "Сбор кода завершен!\nФайл сохранен: " + outputPath;

                Object[] options = {"Открыть файл", "Открыть папку", "Закрыть"};
                int choice = JOptionPane.showOptionDialog(
                        MainFrame.this,
                        message,
                        "Готово",
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        options,
                        options[0]
                );

                if (choice == JOptionPane.YES_OPTION) { // "Открыть файл"
                    openFileOrDirectory(true, outputPath);
                } else if (choice == JOptionPane.NO_OPTION) { // "Открыть папку"
                    openFileOrDirectory(false, outputPath);
                }

            } catch (Exception e) {
                log("✗ Ошибка: " + e.getMessage());
                showError("Ошибка при сборе кода: " + e.getMessage());
            }
        }
    }

    // Вспомогательный метод для открытия файла или папки
    private void openFileOrDirectory(boolean openFile, String path) {
        try {
            if (!Desktop.isDesktopSupported()) {
                showError("Открытие через проводник не поддерживается на этой платформе.");
                return;
            }

            Desktop desktop = Desktop.getDesktop();
            File target = new File(path);

            if (openFile) {
                if (target.exists()) {
                    desktop.open(target);
                } else {
                    showError("Файл не найден: " + path);
                }
            } else {
                File dir = target.getParentFile();
                if (dir != null && dir.exists()) {
                    desktop.open(dir);
                } else {
                    showError("Папка не найдена: " + (dir != null ? dir.getAbsolutePath() : path));
                }
            }
        } catch (IOException e) {
            showError("Ошибка при открытии: " + e.getMessage());
        }
    }

    // Вспомогательный метод для создания иконки
    private static ImageIcon createColorIcon(Color color, int width, int height) {
        java.awt.Image image = new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = (Graphics2D) image.getGraphics();
        g2d.setColor(color);
        g2d.fillRect(0, 0, width, height);
        g2d.dispose();
        return new ImageIcon(image);
    }
}