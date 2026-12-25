package gui;

import exception.InvalidInputException;
import java.awt.*;
import javax.swing.*;
import logic.Validator;

public class WelcomePanel extends JPanel {
    private final JTextField nameField = new JTextField(16);
    private final JLabel feedback = Theme.label(" ", 13);

    public WelcomePanel(MainFrame frame) {
        super(new GridBagLayout());
        setBackground(Theme.BG);
        JPanel box = new JPanel(new GridLayout(0, 1, 10, 10));
        box.setOpaque(false);
        box.add(Theme.label("THE LAST CLUE", 34));
        box.add(Theme.label("Every crime leaves one clue behind.", 14));
        box.add(Theme.label("Enter your detective name:", 14));
        box.add(nameField);
        feedback.setForeground(new Color(255, 120, 120));
        box.add(feedback);
        box.add(Theme.button("Begin", e -> {
            try { frame.login(Validator.validateName(nameField.getText())); feedback.setText(" "); }
            catch (InvalidInputException ex) { feedback.setText(ex.getMessage()); }
        }));
        add(box);
    }
}
