package mms.gui;

import javax.swing.*;

import mms.manager.GymManager;
import mms.model.Member;
import mms.model.Performance;
import mms.model.RegularMember;
import mms.model.TrainerMember;

import java.awt.*;

public class MemberDialog extends JDialog {
    private GymManager manager;
    private Member member;
    private GymManagerGUI parent;
    private boolean isUpdate;
    
    private JTextField idField, firstField, lastField, baseFeeField, trainerFeeField;
    private JComboBox<String> typeCombo;
    private JSpinner monthSpinner, yearSpinner, ratingSpinner;
    private JCheckBox achievedBox;
    
    public MemberDialog(GymManagerGUI parent, GymManager manager, Member member) {
        super(parent, member == null ? "Add Member" : "Update Member", true);
        this.parent = parent;
        this.manager = manager;
        this.member = member;
        this.isUpdate = (member != null);
        
        initDialog();
        if (isUpdate) {
            fillFields();
        }
        setVisible(true);
    }
    
    private void initDialog() {
        setSize(300, 400);
        setLocationRelativeTo(parent);
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Basic info
        panel.add(new JLabel("Type:"));
        typeCombo = new JComboBox<>(new String[]{"REGULAR", "TRAINER"});
        panel.add(typeCombo);
        
        panel.add(new JLabel("ID:"));
        idField = new JTextField();
        panel.add(idField);
        
        panel.add(new JLabel("First Name:"));
        firstField = new JTextField();
        panel.add(firstField);
        
        panel.add(new JLabel("Last Name:"));
        lastField = new JTextField();
        panel.add(lastField);
        
        panel.add(new JLabel("Base Fee:"));
        baseFeeField = new JTextField();
        panel.add(baseFeeField);
        
        panel.add(new JLabel("Trainer Fee:"));
        trainerFeeField = new JTextField("0.0");
        panel.add(trainerFeeField);
        
        // Performance
        panel.add(new JLabel("Month:"));
        monthSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        panel.add(monthSpinner);
        
        panel.add(new JLabel("Year:"));
        yearSpinner = new JSpinner(new SpinnerNumberModel(2025, 2020, 2030, 1));
        panel.add(yearSpinner);
        
        panel.add(new JLabel("Goal Achieved:"));
        achievedBox = new JCheckBox();
        panel.add(achievedBox);
        
        panel.add(new JLabel("Rating (1-5):"));
        ratingSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        panel.add(ratingSpinner);
        
        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton saveButton = new JButton(isUpdate ? "Update" : "Add");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> saveMember());
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Update trainer fee field based on type
        typeCombo.addActionListener(e -> {
            boolean isTrainer = "TRAINER".equals(typeCombo.getSelectedItem());
            trainerFeeField.setEnabled(isTrainer);
        });
    }
    
    private void fillFields() {
        idField.setText(member.getId());
        idField.setEnabled(false); // Can't change ID
        firstField.setText(member.getFirstName());
        lastField.setText(member.getLastName());
        baseFeeField.setText(String.valueOf(member.getBaseMonthlyFee()));
        
        if (member instanceof TrainerMember) {
            typeCombo.setSelectedItem("TRAINER");
            trainerFeeField.setText(String.valueOf(((TrainerMember) member).getTrainerFee()));
        }
        
        Performance perf = member.getPerformance();
        if (perf != null) {
            monthSpinner.setValue(perf.getMonth());
            yearSpinner.setValue(perf.getYear());
            achievedBox.setSelected(perf.isGoalAchieved());
            ratingSpinner.setValue(perf.getRating());
        }
    }
    
    private void saveMember() {
        try {
            String id = idField.getText().trim();
            String firstName = firstField.getText().trim();
            String lastName = lastField.getText().trim();
            
            if (id.isEmpty() || firstName.isEmpty() || lastName.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }
            
            double baseFee = Double.parseDouble(baseFeeField.getText());
            double trainerFee = Double.parseDouble(trainerFeeField.getText());
            
            int month = (Integer) monthSpinner.getValue();
            int year = (Integer) yearSpinner.getValue();
            boolean achieved = achievedBox.isSelected();
            int rating = (Integer) ratingSpinner.getValue();
            
            Performance performance = new Performance(month, year, achieved, rating);
            
            if (isUpdate) {
                // Update existing member
                manager.updateMemberName(id, firstName, lastName);
                manager.updateBaseFee(id, baseFee);
                manager.updatePerformance(id, performance);
                
                // Handle type conversion
                String currentType = member instanceof TrainerMember ? "TRAINER" : "REGULAR";
                String newType = (String) typeCombo.getSelectedItem();
                
                if (!currentType.equals(newType)) {
                    manager.deleteMember(id);
                    Member newMember;
                    if ("TRAINER".equals(newType)) {
                        newMember = new TrainerMember(id, firstName, lastName, baseFee, performance, trainerFee);
                    } else {
                        newMember = new RegularMember(id, firstName, lastName, baseFee, performance);
                    }
                    manager.addMember(newMember);
                } else if (member instanceof TrainerMember) {
                    ((TrainerMember) member).setTrainerFee(trainerFee);
                }
            } else {
                // Add new member
                Member newMember;
                if ("TRAINER".equals(typeCombo.getSelectedItem())) {
                    newMember = new TrainerMember(id, firstName, lastName, baseFee, performance, trainerFee);
                } else {
                    newMember = new RegularMember(id, firstName, lastName, baseFee, performance);
                }
                manager.addMember(newMember);
            }
            
            parent.refreshAfterChange();
            dispose();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}