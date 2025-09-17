package mms.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import mms.manager.GymManager;
import mms.model.Member;
import mms.model.TrainerMember;

import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class GymManagerGUI extends JFrame {
    private GymManager manager;
    private JTable memberTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> searchCombo;
    private JLabel statusLabel;
    
    public GymManagerGUI() {
        manager = new GymManager();
        initGUI();
        loadDefaultData();
    }
    
    private void initGUI() {
        setTitle("Member Management System - GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Top panel with buttons and search
        JPanel topPanel = new JPanel(new FlowLayout());
        
        JButton loadButton = new JButton("Load File");
        JButton saveButton = new JButton("Save File");
        JButton addButton = new JButton("Add Member");
        JButton updateButton = new JButton("Update Member");
        JButton deleteButton = new JButton("Delete Member");
        JButton letterButton = new JButton("Generate Letter");
        JButton refreshButton = new JButton("Refresh");
        
        // Search components
        topPanel.add(new JLabel("Search:"));
        searchField = new JTextField(15);
        searchCombo = new JComboBox<>(new String[]{"Name", "ID", "Rating"});
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Clear");
        
        topPanel.add(loadButton);
        topPanel.add(saveButton);
        topPanel.add(new JSeparator());
        topPanel.add(addButton);
        topPanel.add(updateButton);
        topPanel.add(deleteButton);
        topPanel.add(letterButton);
        topPanel.add(refreshButton);
        topPanel.add(new JSeparator());
        topPanel.add(searchField);
        topPanel.add(searchCombo);
        topPanel.add(searchButton);
        topPanel.add(clearButton);
        
        // Table
        String[] columns = {"Type", "ID", "Name", "Base Fee", "Performance", "Due Fee", "Trainer Fee"};
        tableModel = new DefaultTableModel(columns, 0);
        memberTable = new JTable(tableModel);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(memberTable);
        
        // Status bar
        statusLabel = new JLabel("Ready");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        
        // Add to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(statusLabel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
        
        // Add action listeners
        loadButton.addActionListener(e -> loadFile());
        saveButton.addActionListener(e -> saveFile());
        addButton.addActionListener(e -> showAddDialog());
        updateButton.addActionListener(e -> showUpdateDialog());
        deleteButton.addActionListener(e -> deleteMember());
        letterButton.addActionListener(e -> generateLetter());
        refreshButton.addActionListener(e -> refreshTable());
        searchButton.addActionListener(e -> performSearch());
        clearButton.addActionListener(e -> clearSearch());
    }
    
    private void loadDefaultData() {
        try {
            Path defaultFile = Paths.get("member_data.csv");
            if (defaultFile.toFile().exists()) {
                manager.loadFromCsv(defaultFile);
                refreshTable();
                statusLabel.setText("Loaded default data");
            }
        } catch (Exception e) {
            statusLabel.setText("No default data found");
        }
    }
    
    private void loadFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                manager.loadFromCsv(chooser.getSelectedFile().toPath());
                refreshTable();
                statusLabel.setText("Loaded: " + chooser.getSelectedFile().getName());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error loading file: " + e.getMessage());
            }
        }
    }
    
    private void saveFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                manager.saveToCsv(chooser.getSelectedFile().toPath());
                statusLabel.setText("Saved: " + chooser.getSelectedFile().getName());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage());
            }
        }
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Member member : manager.getMembers()) {
            Object[] row = {
                member instanceof TrainerMember ? "TRAINER" : "REGULAR",
                member.getId(),
                member.getFullName(),
                String.format("$%.2f", member.getBaseMonthlyFee()),
                member.getPerformance() != null ? member.getPerformance().toSummary() : "No data",
                String.format("$%.2f", member.calculateFee()),
                member instanceof TrainerMember ? 
                    String.format("$%.2f", ((TrainerMember) member).getTrainerFee()) : "$0.00"
            };
            tableModel.addRow(row);
        }
        statusLabel.setText("Total members: " + manager.getMembers().size());
    }
    
    private void performSearch() {
        String searchText = searchField.getText().trim();
        String searchType = (String) searchCombo.getSelectedItem();
        
        if (searchText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter search text");
            return;
        }
        
        try {
            List<Member> results = null;
            
            if ("Name".equals(searchType)) {
                results = manager.findByName(searchText);
            } else if ("ID".equals(searchType)) {
                Member found = manager.findById(searchText);
                results = found != null ? List.of(found) : List.of();
            } else if ("Rating".equals(searchType)) {
                int rating = Integer.parseInt(searchText);
                results = manager.findByRating(rating);
            }
            
            if (results != null) {
                displayResults(results);
                statusLabel.setText("Found " + results.size() + " members");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for rating");
        }
    }
    
    private void displayResults(List<Member> results) {
        tableModel.setRowCount(0);
        for (Member member : results) {
            Object[] row = {
                member instanceof TrainerMember ? "TRAINER" : "REGULAR",
                member.getId(),
                member.getFullName(),
                String.format("$%.2f", member.getBaseMonthlyFee()),
                member.getPerformance() != null ? member.getPerformance().toSummary() : "No data",
                String.format("$%.2f", member.calculateFee()),
                member instanceof TrainerMember ? 
                    String.format("$%.2f", ((TrainerMember) member).getTrainerFee()) : "$0.00"
            };
            tableModel.addRow(row);
        }
    }
    
    private void clearSearch() {
        searchField.setText("");
        refreshTable();
    }
    
    private void showAddDialog() {
        new MemberDialog(this, manager, null);
    }
    
    private void showUpdateDialog() {
        int row = memberTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to update");
            return;
        }
        
        String id = (String) tableModel.getValueAt(row, 1);
        Member member = manager.findById(id);
        new MemberDialog(this, manager, member);
    }
    
    private void deleteMember() {
        int row = memberTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to delete");
            return;
        }
        
        String id = (String) tableModel.getValueAt(row, 1);
        String name = (String) tableModel.getValueAt(row, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Delete member: " + name + " (" + id + ")?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            manager.deleteMember(id);
            refreshTable();
            statusLabel.setText("Deleted member: " + name);
        }
    }
    
    private void generateLetter() {
        int row = memberTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member");
            return;
        }
        
        String id = (String) tableModel.getValueAt(row, 1);
        Member member = manager.findById(id);
        
        String letter;
        if (member.getPerformance() != null && member.getPerformance().isGoalAchieved()) {
            letter = manager.appreciationLetter(member);
        } else {
            letter = manager.reminderLetter(member);
        }
        
        JTextArea textArea = new JTextArea(letter);
        textArea.setEditable(false);
        textArea.setRows(5);
        textArea.setColumns(40);
        
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), 
            "Letter for " + member.getFullName(), JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void refreshAfterChange() {
        refreshTable();
    }
}