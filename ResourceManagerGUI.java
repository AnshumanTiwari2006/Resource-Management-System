import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.text.DecimalFormat;

public class ResourceManagerGUI extends JFrame {
    // Theme colors
    private boolean isDarkMode = false;
    private Color bgColor, fgColor, panelBgColor, accentColor, borderColor;

    // Components
    private JTabbedPane tabbedPane;
    private javax.swing.Timer updateTimer;
    private int refreshInterval = 1000; // milliseconds

    // Processes Tab
    private JTable processTable;
    private DefaultTableModel processTableModel;
    private JTextField processSearchField;

    // Performance Tab
    private GraphPanel cpuGraph, memoryGraph, diskGraph, networkGraph;
    private JLabel cpuValueLabel, memValueLabel, diskValueLabel, netValueLabel;
    private JLabel cpuDetailsLabel, memDetailsLabel, diskDetailsLabel, netDetailsLabel;
    private JPanel coresPanel;

    // App History Tab
    private JTable appHistoryTable;
    private DefaultTableModel appHistoryTableModel;

    // Startup Tab
    private JTable startupTable;
    private DefaultTableModel startupTableModel;

    // Users Tab
    private JTable usersTable;
    private DefaultTableModel usersTableModel;

    // Details Tab
    private JTable detailsTable;
    private DefaultTableModel detailsTableModel;

    // Services Tab
    private JTable servicesTable;
    private DefaultTableModel servicesTableModel;

    // Past Processes Tab
    private JTable pastProcessesTable;
    private DefaultTableModel pastProcessesTableModel;

    // Status bar
    private JLabel statusLabel;

    public ResourceManagerGUI() {
        setTitle("Task Manager");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Initialize theme
        applyTheme();

        // Create menu bar
        setJMenuBar(createMenuBar());

        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Add tabs
        tabbedPane.addTab("Processes", createProcessesTab());
        tabbedPane.addTab("Performance", createPerformanceTab());
        tabbedPane.addTab("App history", createAppHistoryTab());
        tabbedPane.addTab("Startup", createStartupTab());
        tabbedPane.addTab("Users", createUsersTab());
        tabbedPane.addTab("Details", createDetailsTab());
        tabbedPane.addTab("Services", createServicesTab());
        tabbedPane.addTab("Past Processes", createPastProcessesTab());

        add(tabbedPane, BorderLayout.CENTER);

        // Create status bar
        add(createStatusBar(), BorderLayout.SOUTH);

        // Start update timer
        updateTimer = new javax.swing.Timer(refreshInterval, e -> updateAllData());
        updateTimer.start();

        // Initial data load
        updateAllData();

        setVisible(true);
    }

    // ===== THEME MANAGEMENT =====
    private void applyTheme() {
        if (isDarkMode) {
            bgColor = new Color(32, 32, 32);
            fgColor = new Color(255, 255, 255);
            panelBgColor = new Color(45, 45, 45);
            accentColor = new Color(96, 205, 255);
            borderColor = new Color(63, 63, 63);
        } else {
            bgColor = new Color(255, 255, 255);
            fgColor = new Color(0, 0, 0);
            panelBgColor = new Color(245, 245, 245);
            accentColor = new Color(0, 120, 215);
            borderColor = new Color(224, 224, 224);
        }

        getContentPane().setBackground(bgColor);
    }

    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        applyTheme();

        // Apply theme to all components
        applyThemeToComponents(getContentPane());

        // Refresh UI
        SwingUtilities.updateComponentTreeUI(this);
        repaint();
    }

    private void applyThemeToComponents(Container container) {
        container.setBackground(bgColor);
        container.setForeground(fgColor);

        for (Component comp : container.getComponents()) {
            if (comp instanceof JPanel) {
                comp.setBackground(bgColor);
                comp.setForeground(fgColor);
            } else if (comp instanceof JTable) {
                comp.setBackground(Color.WHITE);
                comp.setForeground(Color.BLACK);
            } else if (comp instanceof JLabel) {
                comp.setForeground(fgColor);
            }

            if (comp instanceof Container) {
                applyThemeToComponents((Container) comp);
            }
        }
    }

    // ===== MENU BAR =====
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem runNewTask = new JMenuItem("Run new task");
        runNewTask.addActionListener(e -> showRunNewTaskDialog());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(runNewTask);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Options menu
        JMenu optionsMenu = new JMenu("Options");
        JCheckBoxMenuItem alwaysOnTop = new JCheckBoxMenuItem("Always on top");
        alwaysOnTop.addActionListener(e -> setAlwaysOnTop(alwaysOnTop.isSelected()));

        JMenuItem themeToggle = new JMenuItem("Toggle Dark/Light Mode");
        themeToggle.addActionListener(e -> toggleTheme());

        JMenu refreshSpeed = new JMenu("Update speed");
        ButtonGroup refreshGroup = new ButtonGroup();

        JRadioButtonMenuItem highSpeed = new JRadioButtonMenuItem("High (0.5s)");
        JRadioButtonMenuItem normalSpeed = new JRadioButtonMenuItem("Normal (1s)", true);
        JRadioButtonMenuItem lowSpeed = new JRadioButtonMenuItem("Low (2s)");
        JRadioButtonMenuItem paused = new JRadioButtonMenuItem("Paused");

        highSpeed.addActionListener(e -> setRefreshInterval(500));
        normalSpeed.addActionListener(e -> setRefreshInterval(1000));
        lowSpeed.addActionListener(e -> setRefreshInterval(2000));
        paused.addActionListener(e -> updateTimer.stop());

        refreshGroup.add(highSpeed);
        refreshGroup.add(normalSpeed);
        refreshGroup.add(lowSpeed);
        refreshGroup.add(paused);

        refreshSpeed.add(highSpeed);
        refreshSpeed.add(normalSpeed);
        refreshSpeed.add(lowSpeed);
        refreshSpeed.add(paused);

        optionsMenu.add(alwaysOnTop);
        optionsMenu.add(themeToggle);
        optionsMenu.add(refreshSpeed);

        // View menu
        JMenu viewMenu = new JMenu("View");
        JMenuItem expandAll = new JMenuItem("Expand all");
        JMenuItem collapseAll = new JMenuItem("Collapse all");
        viewMenu.add(expandAll);
        viewMenu.add(collapseAll);

        menuBar.add(fileMenu);
        menuBar.add(optionsMenu);
        menuBar.add(viewMenu);

        return menuBar;
    }

    private void setRefreshInterval(int interval) {
        refreshInterval = interval;
        updateTimer.stop();
        updateTimer = new javax.swing.Timer(refreshInterval, e -> updateAllData());
        updateTimer.start();
    }

    // ===== RUN NEW TASK =====
    private void showRunNewTaskDialog() {
        JDialog dialog = new JDialog(this, "Create new task", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(500, 200);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Top label
        JLabel label = new JLabel("Type the name of a program, folder, document, or Internet resource:");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        JLabel openLabel = new JLabel("Open:");
        openLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        JTextField commandField = new JTextField();
        commandField.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JButton browseButton = new JButton("Browse...");
        browseButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        browseButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(dialog);
            if (result == JFileChooser.APPROVE_OPTION) {
                commandField.setText(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        JPanel fieldPanel = new JPanel(new BorderLayout(5, 0));
        fieldPanel.add(commandField, BorderLayout.CENTER);
        fieldPanel.add(browseButton, BorderLayout.EAST);

        inputPanel.add(openLabel, BorderLayout.WEST);
        inputPanel.add(fieldPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");

        okButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        okButton.addActionListener(e -> {
            String command = commandField.getText().trim();
            if (!command.isEmpty()) {
                try {
                    ProcessBuilder pb = new ProcessBuilder(command);
                    pb.start();
                    JOptionPane.showMessageDialog(dialog,
                            "Process started successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    updateProcessesData();
                } catch (Exception ex) {
                    // Try with cmd /c for commands
                    try {
                        ProcessBuilder pb = new ProcessBuilder("cmd", "/c", command);
                        pb.start();
                        JOptionPane.showMessageDialog(dialog,
                                "Process started successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        updateProcessesData();
                    } catch (Exception ex2) {
                        JOptionPane.showMessageDialog(dialog,
                                "Failed to start process: " + ex2.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        mainPanel.add(label, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    // ===== PROCESSES TAB =====
    private JPanel createProcessesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("🔍 Search:"));
        processSearchField = new JTextField(20);
        processSearchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filterProcessTable();
            }
        });
        searchPanel.add(processSearchField);

        // Process table
        String[] columns = { "Name", "PID", "Status", "CPU %", "Memory", "User" };
        processTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        processTable = new JTable(processTableModel);
        processTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        processTable.setRowHeight(22);
        processTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        processTable.setAutoCreateRowSorter(true);

        // Custom renderer for highlighting high CPU
        processTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    try {
                        String cpuStr = table.getValueAt(row, 3).toString().replace("%", "");
                        double cpu = Double.parseDouble(cpuStr);
                        if (cpu > 50) {
                            c.setBackground(new Color(255, 244, 206));
                        } else {
                            c.setBackground(Color.WHITE);
                        }
                    } catch (Exception e) {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });

        // Context menu
        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem endTask = new JMenuItem("End task");
        JMenuItem goToDetails = new JMenuItem("Go to details");
        JMenuItem properties = new JMenuItem("Properties");

        endTask.addActionListener(e -> endSelectedProcess());
        goToDetails.addActionListener(e -> {
            tabbedPane.setSelectedIndex(5); // Switch to Details tab
        });

        contextMenu.add(endTask);
        contextMenu.add(goToDetails);
        contextMenu.addSeparator();
        contextMenu.add(properties);

        processTable.setComponentPopupMenu(contextMenu);

        JScrollPane scrollPane = new JScrollPane(processTable);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton endTaskButton = new JButton("End task");
        endTaskButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        endTaskButton.addActionListener(e -> endSelectedProcess());
        buttonPanel.add(endTaskButton);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void filterProcessTable() {
        String searchText = processSearchField.getText().toLowerCase();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(processTableModel);
        processTable.setRowSorter(sorter);

        if (searchText.length() == 0) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + searchText));
        }
    }

    private void endSelectedProcess() {
        int selectedRow = processTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a process to end.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = processTable.convertRowIndexToModel(selectedRow);
        String processName = processTableModel.getValueAt(modelRow, 0).toString();
        long pid = Long.parseLong(processTableModel.getValueAt(modelRow, 1).toString());

        int confirm = JOptionPane.showConfirmDialog(this,
                "Do you want to end \"" + processName + "\" (PID: " + pid + ")?",
                "End Process", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = ResourceMonitor.forceKillProcess(pid);
            if (success) {
                DatabaseHandler.logProcessEvent("KILLED", processName, pid);
                DatabaseHandler.logProcessKilled(processName, pid);
                JOptionPane.showMessageDialog(this, "Process terminated successfully.");
                updateProcessesData();
                updatePastProcessesData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to terminate process.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ===== PERFORMANCE TAB =====
    private JPanel createPerformanceTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Left sidebar with resource list
        JPanel sidebar = new JPanel(new GridLayout(4, 1, 5, 5));
        sidebar.setPreferredSize(new Dimension(150, 0));

        JButton cpuBtn = createSidebarButton("CPU");
        JButton memBtn = createSidebarButton("Memory");
        JButton diskBtn = createSidebarButton("Disk");
        JButton netBtn = createSidebarButton("Network");

        sidebar.add(cpuBtn);
        sidebar.add(memBtn);
        sidebar.add(diskBtn);
        sidebar.add(netBtn);

        // Main performance panel
        JPanel mainPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        // CPU Panel
        JPanel cpuPanel = createPerformanceCard("CPU", Color.decode("#0078D4"));
        cpuGraph = new GraphPanel("CPU Usage", Color.decode("#0078D4"));
        cpuValueLabel = new JLabel("0%");
        cpuValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        cpuDetailsLabel = new JLabel("<html>Speed: 0.0 GHz<br>Processes: 0<br>Threads: 0<br>Uptime: 0:00:00</html>");
        cpuDetailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        cpuPanel.add(cpuValueLabel, BorderLayout.NORTH);
        cpuPanel.add(cpuGraph, BorderLayout.CENTER);
        cpuPanel.add(cpuDetailsLabel, BorderLayout.SOUTH);

        // Memory Panel
        JPanel memPanel = createPerformanceCard("Memory", Color.decode("#107C10"));
        memoryGraph = new GraphPanel("Memory Usage", Color.decode("#107C10"));
        memValueLabel = new JLabel("0%");
        memValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        memDetailsLabel = new JLabel("<html>Available: 0 GB<br>Total: 0 GB</html>");
        memDetailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        memPanel.add(memValueLabel, BorderLayout.NORTH);
        memPanel.add(memoryGraph, BorderLayout.CENTER);
        memPanel.add(memDetailsLabel, BorderLayout.SOUTH);

        // Disk Panel
        JPanel diskPanel = createPerformanceCard("Disk", Color.decode("#FFB900"));
        diskGraph = new GraphPanel("Disk Usage", Color.decode("#FFB900"));
        diskValueLabel = new JLabel("0%");
        diskValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        diskDetailsLabel = new JLabel("<html>Active time: 0%<br>Read: 0 MB/s<br>Write: 0 MB/s</html>");
        diskDetailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        diskPanel.add(diskValueLabel, BorderLayout.NORTH);
        diskPanel.add(diskGraph, BorderLayout.CENTER);
        diskPanel.add(diskDetailsLabel, BorderLayout.SOUTH);

        // Network Panel
        JPanel netPanel = createPerformanceCard("Network", Color.decode("#E81123"));
        networkGraph = new GraphPanel("Network Usage", Color.decode("#E81123"));
        netValueLabel = new JLabel("0 Kbps");
        netValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        netDetailsLabel = new JLabel("<html>Send: 0 KB/s<br>Receive: 0 KB/s</html>");
        netDetailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        netPanel.add(netValueLabel, BorderLayout.NORTH);
        netPanel.add(networkGraph, BorderLayout.CENTER);
        netPanel.add(netDetailsLabel, BorderLayout.SOUTH);

        mainPanel.add(cpuPanel);
        mainPanel.add(memPanel);
        mainPanel.add(diskPanel);
        mainPanel.add(netPanel);

        panel.add(sidebar, BorderLayout.WEST);
        panel.add(mainPanel, BorderLayout.CENTER);

        return panel;
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        return btn;
    }

    private JPanel createPerformanceCard(String title, Color color) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(color, 2), title,
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12), color));
        return panel;
    }

    // ===== APP HISTORY TAB =====
    private JPanel createAppHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with filter
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Show usage for:"));
        JComboBox<String> timeFilter = new JComboBox<>(new String[] { "1 day", "7 days", "30 days" });
        topPanel.add(timeFilter);

        JButton deleteHistory = new JButton("Delete usage history");
        deleteHistory.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete all app usage history?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                DatabaseHandler.clearAppHistory();
                updateAppHistoryData();
            }
        });
        topPanel.add(deleteHistory);

        // Table
        String[] columns = { "Name", "CPU time", "Network", "Metered network", "Tile updates" };
        appHistoryTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        appHistoryTable = new JTable(appHistoryTableModel);
        appHistoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        appHistoryTable.setRowHeight(22);
        appHistoryTable.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(appHistoryTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ===== STARTUP TAB =====
    private JPanel createStartupTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] columns = { "Name", "Publisher", "Status", "Startup impact" };
        startupTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        startupTable = new JTable(startupTableModel);
        startupTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        startupTable.setRowHeight(22);
        startupTable.setAutoCreateRowSorter(true);

        // Context menu
        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem enable = new JMenuItem("Enable");
        JMenuItem disable = new JMenuItem("Disable");

        enable.addActionListener(e -> toggleStartupItem(true));
        disable.addActionListener(e -> toggleStartupItem(false));

        contextMenu.add(enable);
        contextMenu.add(disable);
        startupTable.setComponentPopupMenu(contextMenu);

        JScrollPane scrollPane = new JScrollPane(startupTable);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton enableBtn = new JButton("Enable");
        JButton disableBtn = new JButton("Disable");

        enableBtn.addActionListener(e -> toggleStartupItem(true));
        disableBtn.addActionListener(e -> toggleStartupItem(false));

        buttonPanel.add(enableBtn);
        buttonPanel.add(disableBtn);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void toggleStartupItem(boolean enable) {
        int selectedRow = startupTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a startup item.");
            return;
        }

        int modelRow = startupTable.convertRowIndexToModel(selectedRow);
        String name = startupTableModel.getValueAt(modelRow, 0).toString();

        boolean success = ResourceMonitor.toggleStartupProgram(name, enable);
        if (success) {
            startupTableModel.setValueAt(enable ? "Enabled" : "Disabled", modelRow, 2);
        }
    }

    // ===== USERS TAB =====
    private JPanel createUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] columns = { "User", "Status", "CPU %", "Memory %", "Disk %", "Network %" };
        usersTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        usersTable = new JTable(usersTableModel);
        usersTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        usersTable.setRowHeight(22);

        JScrollPane scrollPane = new JScrollPane(usersTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ===== DETAILS TAB =====
    private JPanel createDetailsTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] columns = { "Name", "PID", "Status", "User name", "CPU %", "Memory", "Description" };
        detailsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        detailsTable = new JTable(detailsTableModel);
        detailsTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        detailsTable.setRowHeight(22);
        detailsTable.setAutoCreateRowSorter(true);

        // Context menu
        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem endProcess = new JMenuItem("End process");
        JMenuItem endProcessTree = new JMenuItem("End process tree");
        JMenuItem setPriority = new JMenuItem("Set priority");

        endProcess.addActionListener(e -> endSelectedProcess());

        contextMenu.add(endProcess);
        contextMenu.add(endProcessTree);
        contextMenu.addSeparator();
        contextMenu.add(setPriority);

        detailsTable.setComponentPopupMenu(contextMenu);

        JScrollPane scrollPane = new JScrollPane(detailsTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ===== SERVICES TAB =====
    private JPanel createServicesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        String[] columns = { "Name", "PID", "Description", "Status", "Group" };
        servicesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        servicesTable = new JTable(servicesTableModel);
        servicesTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        servicesTable.setRowHeight(22);
        servicesTable.setAutoCreateRowSorter(true);

        // Context menu
        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem start = new JMenuItem("Start");
        JMenuItem stop = new JMenuItem("Stop");
        JMenuItem restart = new JMenuItem("Restart");

        contextMenu.add(start);
        contextMenu.add(stop);
        contextMenu.add(restart);

        servicesTable.setComponentPopupMenu(contextMenu);

        JScrollPane scrollPane = new JScrollPane(servicesTable);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton openServices = new JButton("Open Services");
        buttonPanel.add(openServices);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ===== STATUS BAR =====
    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        statusBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor));
        statusBar.setBackground(panelBgColor);

        statusLabel = new JLabel("Processes: 0 | CPU: 0% | Memory: 0% | Disk: 0% | Network: 0 Kbps");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        statusBar.add(statusLabel);

        return statusBar;
    }

    // ===== PAST PROCESSES TAB =====
    private JPanel createPastProcessesTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with info and buttons
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel infoLabel = new JLabel("Process activity history (500 most recent events)");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshButton = new JButton("Refresh");
        JButton clearButton = new JButton("Clear History");
        JButton exportButton = new JButton("Export to CSV");

        refreshButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        clearButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        exportButton.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        refreshButton.addActionListener(e -> updatePastProcessesData());
        clearButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Clear all process activity history?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                DatabaseHandler.clearProcessActivityLogs();
                DatabaseHandler.generateSampleLogs(); // Regenerate sample data
                updatePastProcessesData();
            }
        });
        exportButton.addActionListener(e -> {
            boolean success = DatabaseHandler.exportLogsToCSV("process_activity_export.csv");
            if (success) {
                JOptionPane.showMessageDialog(this, "Exported to process_activity_export.csv");
            } else {
                JOptionPane.showMessageDialog(this, "Export failed", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        buttonPanel.add(refreshButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exportButton);

        topPanel.add(infoLabel, BorderLayout.WEST);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        // Table
        String[] columns = { "Timestamp", "Event", "Process Name", "PID", "Details" };
        pastProcessesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        pastProcessesTable = new JTable(pastProcessesTableModel);
        pastProcessesTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        pastProcessesTable.setRowHeight(22);
        pastProcessesTable.setAutoCreateRowSorter(true);

        // Custom renderer for event types
        pastProcessesTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected && column == 1) {
                    String event = table.getValueAt(row, 1).toString();
                    switch (event) {
                        case "CREATED":
                            c.setBackground(new Color(220, 255, 220)); // Light green
                            break;
                        case "STARTED":
                            c.setBackground(new Color(220, 240, 255)); // Light blue
                            break;
                        case "STOPPED":
                            c.setBackground(new Color(255, 255, 220)); // Light yellow
                            break;
                        case "KILLED":
                            c.setBackground(new Color(255, 220, 220)); // Light red
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                    }
                } else if (!isSelected) {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(pastProcessesTable);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ===== DATA UPDATE METHODS =====
    private void updateAllData() {
        int selectedTab = tabbedPane.getSelectedIndex();

        // Always update status bar
        updateStatusBar();

        // Update only the visible tab for performance
        switch (selectedTab) {
            case 0:
                updateProcessesData();
                break;
            case 1:
                updatePerformanceData();
                break;
            case 2:
                updateAppHistoryData();
                break;
            case 3:
                updateStartupData();
                break;
            case 4:
                updateUsersData();
                break;
            case 5:
                updateDetailsData();
                break;
            case 6:
                updateServicesData();
                break;
            case 7:
                updatePastProcessesData();
                break;
        }
    }

    private void updateProcessesData() {
        List<ResourceMonitor.ProcessInfo> processes = ResourceMonitor.getRunningProcesses();

        // Store selection
        int selectedRow = processTable.getSelectedRow();
        Long selectedPID = null;
        if (selectedRow != -1) {
            int modelRow = processTable.convertRowIndexToModel(selectedRow);
            selectedPID = Long.parseLong(processTableModel.getValueAt(modelRow, 1).toString());
        }

        processTableModel.setRowCount(0);

        for (ResourceMonitor.ProcessInfo p : processes) {
            processTableModel.addRow(new Object[] {
                    p.name,
                    p.pid,
                    p.status,
                    String.format("%.1f", p.cpuPercent),
                    p.getMemoryMB(),
                    p.userName
            });
        }

        // Restore selection
        if (selectedPID != null) {
            for (int i = 0; i < processTableModel.getRowCount(); i++) {
                if (Long.parseLong(processTableModel.getValueAt(i, 1).toString()) == selectedPID) {
                    int viewRow = processTable.convertRowIndexToView(i);
                    processTable.setRowSelectionInterval(viewRow, viewRow);
                    break;
                }
            }
        }
    }

    private void updatePerformanceData() {
        // CPU
        double cpu = ResourceMonitor.getCPUUsage();
        cpuValueLabel.setText(String.format("%.0f%%", cpu));
        cpuGraph.updateData(ResourceMonitor.getCPUHistory());
        cpuDetailsLabel.setText(String.format(
                "<html>Cores: %d<br>Processes: %d<br>Threads: %d<br>Uptime: %s</html>",
                ResourceMonitor.getCPUCoreCount(),
                ResourceMonitor.getProcessCount(),
                ResourceMonitor.getThreadCount(),
                ResourceMonitor.getSystemUptime()));

        // Memory
        double mem = ResourceMonitor.getMemoryUsage();
        memValueLabel.setText(String.format("%.0f%%", mem));
        memoryGraph.updateData(ResourceMonitor.getMemoryHistory());
        memDetailsLabel.setText(String.format(
                "<html>In use: %d GB<br>Available: %d GB<br>Total: %d GB</html>",
                ResourceMonitor.getUsedMemoryGB(),
                ResourceMonitor.getAvailableMemoryGB(),
                ResourceMonitor.getTotalMemoryGB()));

        // Disk - Show all drives
        List<Character> drives = ResourceMonitor.getAvailableDrives();
        if (!drives.isEmpty()) {
            StringBuilder diskInfo = new StringBuilder("<html>");
            double totalUsage = 0;
            for (Character drive : drives) {
                double usage = ResourceMonitor.getDiskUsage(drive);
                totalUsage += usage;
                diskInfo.append(String.format("%s: %.0f%%<br>", drive, usage));
            }
            double avgUsage = totalUsage / drives.size();
            diskValueLabel.setText(String.format("%.0f%%", avgUsage));
            diskInfo.append("</html>");
            diskDetailsLabel.setText(diskInfo.toString());
        } else {
            diskValueLabel.setText("0%");
        }

        // Network
        ResourceMonitor.NetworkStats netStats = ResourceMonitor.getNetworkStats();
        double totalSpeed = netStats.uploadSpeed + netStats.downloadSpeed;
        netValueLabel.setText(String.format("%.0f Kbps", totalSpeed));
        networkGraph.updateData(ResourceMonitor.getNetworkHistory());
        netDetailsLabel.setText(String.format(
                "<html>Send: %.1f KB/s<br>Receive: %.1f KB/s</html>",
                netStats.uploadSpeed,
                netStats.downloadSpeed));
    }

    private void updateAppHistoryData() {
        Map<String, DatabaseHandler.AppHistoryEntry> history = DatabaseHandler.getAggregatedAppHistory();

        appHistoryTableModel.setRowCount(0);

        for (DatabaseHandler.AppHistoryEntry entry : history.values()) {
            appHistoryTableModel.addRow(new Object[] {
                    entry.appName,
                    entry.getCPUTimeFormatted(),
                    entry.getNetworkFormatted(),
                    "0 MB",
                    "0"
            });
        }
    }

    private void updateStartupData() {
        List<ResourceMonitor.StartupProgram> programs = ResourceMonitor.getStartupPrograms();

        startupTableModel.setRowCount(0);

        for (ResourceMonitor.StartupProgram p : programs) {
            startupTableModel.addRow(new Object[] {
                    p.name,
                    p.publisher,
                    p.enabled ? "Enabled" : "Disabled",
                    p.impact
            });
        }
    }

    private void updateUsersData() {
        List<ResourceMonitor.UserSession> users = ResourceMonitor.getLoggedInUsers();

        usersTableModel.setRowCount(0);

        for (ResourceMonitor.UserSession user : users) {
            usersTableModel.addRow(new Object[] {
                    user.userName,
                    user.status,
                    String.format("%.1f%%", user.cpuPercent),
                    String.format("%.1f%%", user.memoryPercent),
                    "0%",
                    "0%"
            });
        }
    }

    private void updateDetailsData() {
        List<ResourceMonitor.ProcessInfo> processes = ResourceMonitor.getRunningProcesses();

        detailsTableModel.setRowCount(0);

        for (ResourceMonitor.ProcessInfo p : processes) {
            detailsTableModel.addRow(new Object[] {
                    p.name,
                    p.pid,
                    p.status,
                    p.userName,
                    String.format("%.1f", p.cpuPercent),
                    p.getMemoryMB(),
                    p.description
            });
        }
    }

    private void updateServicesData() {
        List<ResourceMonitor.ServiceInfo> services = ResourceMonitor.getSystemServices();

        servicesTableModel.setRowCount(0);

        for (ResourceMonitor.ServiceInfo s : services) {
            servicesTableModel.addRow(new Object[] {
                    s.name,
                    s.pid > 0 ? String.valueOf(s.pid) : "",
                    s.description,
                    s.status,
                    s.group
            });
        }
    }

    private void updateStatusBar() {
        double cpu = ResourceMonitor.getCPUUsage();
        double mem = ResourceMonitor.getMemoryUsage();
        List<Character> drives = ResourceMonitor.getAvailableDrives();
        double disk = drives.isEmpty() ? 0 : ResourceMonitor.getDiskUsage(drives.get(0));
        ResourceMonitor.NetworkStats netStats = ResourceMonitor.getNetworkStats();
        int processes = ResourceMonitor.getProcessCount();

        statusLabel.setText(String.format(
                "Processes: %d | CPU: %.0f%% | Memory: %.0f%% | Disk: %.0f%% | Network: %.0f Kbps",
                processes, cpu, mem, disk, netStats.uploadSpeed + netStats.downloadSpeed));
    }

    // ===== GRAPH PANEL =====
    class GraphPanel extends JPanel {
        private String title;
        private Color color;
        private List<Double> data;

        public GraphPanel(String title, Color color) {
            this.title = title;
            this.color = color;
            this.data = new ArrayList<>();
            setPreferredSize(new Dimension(0, 100));
            setBackground(Color.WHITE);
        }

        public void updateData(List<Double> newData) {
            this.data = new ArrayList<>(newData);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            // Draw grid
            g2d.setColor(new Color(240, 240, 240));
            for (int i = 0; i <= 4; i++) {
                int y = i * height / 4;
                g2d.drawLine(0, y, width, y);
            }

            if (data.isEmpty())
                return;

            // Draw graph line
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(2));

            int pointCount = data.size();
            for (int i = 1; i < pointCount; i++) {
                int x1 = (i - 1) * width / Math.max(1, pointCount - 1);
                int y1 = height - (int) (data.get(i - 1) * height / 100);

                int x2 = i * width / Math.max(1, pointCount - 1);
                int y2 = height - (int) (data.get(i) * height / 100);

                g2d.drawLine(x1, y1, x2, y2);
            }

            // Fill area under curve
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
            int[] xPoints = new int[pointCount + 2];
            int[] yPoints = new int[pointCount + 2];

            for (int i = 0; i < pointCount; i++) {
                xPoints[i] = i * width / Math.max(1, pointCount - 1);
                yPoints[i] = height - (int) (data.get(i) * height / 100);
            }
            xPoints[pointCount] = width;
            yPoints[pointCount] = height;
            xPoints[pointCount + 1] = 0;
            yPoints[pointCount + 1] = height;

            g2d.fillPolygon(xPoints, yPoints, pointCount + 2);
        }
    }

    private void updatePastProcessesData() {
        List<DatabaseHandler.ProcessActivityLog> logs = DatabaseHandler.getProcessActivityLogs();

        pastProcessesTableModel.setRowCount(0);

        // Show most recent 500 logs
        int startIndex = Math.max(0, logs.size() - 500);
        for (int i = startIndex; i < logs.size(); i++) {
            DatabaseHandler.ProcessActivityLog log = logs.get(i);
            pastProcessesTableModel.addRow(new Object[] {
                    log.timestamp,
                    log.eventType,
                    log.processName,
                    log.pid,
                    log.details
            });
        }
    }

    // ===== MAIN METHOD =====
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ResourceManagerGUI());
    }
}