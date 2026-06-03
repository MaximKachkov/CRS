package com.mycompany.crsproject.ui;

import com.mycompany.crsproject.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {

    private final AppContext ctx;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;
    private JButton btnLogin;
    private JButton btnExit;
    private JLabel lblStatus;

    private char defaultEcho;

    public LoginFrame() {
        this(new AppContext());
    }

    public LoginFrame(AppContext ctx) {
        super("CRS - Login");
        this.ctx = (ctx == null) ? new AppContext() : ctx;

        buildUi();
        wireEvents();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 340));
        setSize(560, 380);
        setLocationRelativeTo(null);
        setResizable(true);

        getRootPane().setDefaultButton(btnLogin); // allow Enter key to trigger login
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel header = new JPanel(new BorderLayout(0, 6));
        header.setOpaque(false);

        JLabel title = new JLabel("Course Recovery System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));

        JLabel subtitle = new JLabel("Login to continue");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 13f));
        subtitle.setForeground(new Color(90, 90, 90));

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(16, 16, 16, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblU = new JLabel("Username");
        JLabel lblP = new JLabel("Password");

        txtUsername = new JTextField(22);
        txtPassword = new JPasswordField(22);
        defaultEcho = txtPassword.getEchoChar(); // keep original echo char so we can restore it

        chkShowPassword = new JCheckBox("Show password");
        chkShowPassword.setOpaque(false);

        lblStatus = new JLabel(" ");
        lblStatus.setForeground(new Color(120, 120, 120));

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        card.add(lblU, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1;
        card.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        card.add(lblP, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1;
        card.add(txtPassword, gbc);

        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1;
        card.add(chkShowPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        card.add(lblStatus, gbc);

        root.add(card, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setBorder(new EmptyBorder(14, 0, 0, 0));
        footer.setOpaque(false);

        btnExit = new JButton("Exit");
        btnLogin = new JButton("Login");

        footer.add(btnExit);
        footer.add(btnLogin);

        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void wireEvents() {
        btnExit.addActionListener(e -> System.exit(0)); // quick exit from login screen

        chkShowPassword.addActionListener(e -> {
            // toggle password visibility by changing echo char
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar(defaultEcho);
            }
        });

        btnLogin.addActionListener(e -> doLogin()); // run login flow

        getRootPane().registerKeyboardAction(
                e -> System.exit(0), // ESC closes app from login screen
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent e) {
                txtUsername.requestFocusInWindow(); // focus username first for better UX
            }
        });
    }

    private void doLogin() {
        String username = (txtUsername.getText() == null) ? "" : txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()); // read password as entered

        if (username.isEmpty() || password.isEmpty()) {
            UiDialogs.warn(this, "Please enter username and password.");
            return;
        }

        setBusy(true, "Logging in..."); // lock UI during background auth call

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() {
                return ctx.auth().login(username, password); // do auth off the EDT
            }

            @Override
            protected void done() {
                try {
                    User user = get(); // retrieve result of background work

                    if (user == null) {
                        setBusy(false, "Login failed. Try again.");
                        UiDialogs.error(LoginFrame.this,
                                "Login failed. Check username/password or account may be deactivated.");
                        return;
                    }

                    // open main window when login succeeds
                    MainFrame main = new MainFrame(ctx.auth(), user);
                    main.setVisible(true);
                    dispose(); // close login window

                } catch (Exception ex) {
                    setBusy(false, "Login error.");
                    UiDialogs.error(LoginFrame.this, "Error during login.", ex);
                }
            }
        };

        worker.execute(); // start SwingWorker
    }

    private void setBusy(boolean busy, String statusText) {
        // enable/disable inputs so user can't double-submit while logging in
        btnLogin.setEnabled(!busy);
        btnExit.setEnabled(!busy);
        txtUsername.setEnabled(!busy);
        txtPassword.setEnabled(!busy);
        chkShowPassword.setEnabled(!busy);

        lblStatus.setText((statusText == null) ? " " : statusText); // keep label non-empty for layout stability
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }
}
