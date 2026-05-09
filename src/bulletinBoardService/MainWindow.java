package bulletinBoardService;

import java.awt.EventQueue;
import java.awt.Font;
import java.lang.reflect.Proxy;
import java.net.InetAddress;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class MainWindow extends JFrame {

    private JPanel contentPane;

    private JTextField textFieldMessage;
    private JTextField textFieldGroup;
    private JTextField textFieldPort;
    private JTextField textFieldName;

    private JTextArea textArea;

    private Messanger messanger = null;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {

        EventQueue.invokeLater(new Runnable() {

            public void run() {

                try {

                    MainWindow frame = new MainWindow();

                    frame.setVisible(true);

                } catch (Exception e) {

                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the frame.
     */
    public MainWindow() {

        setTitle("Чат конференції");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setBounds(100, 100, 640, 420);

        contentPane = new JPanel();

        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

        setContentPane(contentPane);

        contentPane.setLayout(null);

        // ===== Верхнє поле повідомлення =====

        textFieldMessage = new JTextField();

        textFieldMessage.setBounds(20, 20, 420, 25);

        contentPane.add(textFieldMessage);

        textFieldMessage.setColumns(10);

        // ===== Кнопка Надіслати =====

        JButton btnSend = new JButton("Надіслати");

        btnSend.setBounds(455, 20, 140, 25);

        contentPane.add(btnSend);

        // ===== Labels =====

        JLabel lblGroup = new JLabel("Група");

        lblGroup.setFont(new Font("Tahoma", Font.BOLD, 12));

        lblGroup.setBounds(20, 70, 60, 20);

        contentPane.add(lblGroup);

        JLabel lblPort = new JLabel("Порт");

        lblPort.setFont(new Font("Tahoma", Font.BOLD, 12));

        lblPort.setBounds(20, 120, 60, 20);

        contentPane.add(lblPort);

        JLabel lblName = new JLabel("Ім'я");

        lblName.setFont(new Font("Tahoma", Font.BOLD, 12));

        lblName.setBounds(20, 170, 60, 20);

        contentPane.add(lblName);

        // ===== Поля =====

        textFieldGroup = new JTextField("224.0.0.1");

        textFieldGroup.setBounds(70, 70, 120, 25);

        contentPane.add(textFieldGroup);

        textFieldPort = new JTextField("12345");

        textFieldPort.setBounds(70, 120, 120, 25);

        contentPane.add(textFieldPort);

        textFieldName = new JTextField("User");

        textFieldName.setBounds(70, 170, 120, 25);

        contentPane.add(textFieldName);

        // ===== TextArea =====

        JScrollPane scrollPane = new JScrollPane();

        scrollPane.setBounds(210, 70, 385, 250);

        contentPane.add(scrollPane);

        textArea = new JTextArea();

        scrollPane.setViewportView(textArea);

        // ===== Buttons =====

        JButton btnConnect = new JButton("З'єднати");

        btnConnect.setBounds(20, 340, 120, 25);

        contentPane.add(btnConnect);

        JButton btnDisconnect = new JButton("Роз'єднати");

        btnDisconnect.setBounds(150, 340, 120, 25);

        contentPane.add(btnDisconnect);

        JButton btnClear = new JButton("Очистити");

        btnClear.setBounds(280, 340, 120, 25);

        contentPane.add(btnClear);

        JButton btnExit = new JButton("Завершити");

        btnExit.setBounds(410, 340, 120, 25);

        contentPane.add(btnExit);

        // ====================================================
        // CONNECT
        // ====================================================

        btnConnect.addActionListener(e -> {

            try {

                String groupName =
                        textFieldGroup.getText();

                int port =
                        Integer.parseInt(
                                textFieldPort.getText());

                String name =
                        textFieldName.getText();

                InetAddress addr =
                        InetAddress.getByName(groupName);

                UITasks ui =
                        (UITasks) Proxy.newProxyInstance(
                                getClass().getClassLoader(),
                                new Class[]{UITasks.class},
                                new EDTInvocationHandler(
                                        new UITasksImpl()));

                messanger =
                        new MessangerImpl(
                                addr,
                                port,
                                name,
                                ui);

                messanger.start();

                textArea.append("Connected...\n");

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        null,
                        "Помилка з'єднання\n" +
                                ex.getMessage());
            }
        });

        // ====================================================
        // SEND
        // ====================================================

        btnSend.addActionListener(e -> {

            if (messanger != null) {

                messanger.send();
            }
        });

        // ====================================================
        // DISCONNECT
        // ====================================================

        btnDisconnect.addActionListener(e -> {

            if (messanger != null) {

                messanger.stop();

                textArea.append("Disconnected...\n");
            }
        });

        // ====================================================
        // CLEAR
        // ====================================================

        btnClear.addActionListener(e -> {

            textArea.setText("");
        });

        // ====================================================
        // EXIT
        // ====================================================

        btnExit.addActionListener(e -> {

            if (messanger != null) {

                messanger.stop();
            }

            System.exit(0);
        });
    }

    // ====================================================
    // INNER CLASS
    // ====================================================

    private class UITasksImpl implements UITasks {

        @Override
        public String getMessage() {

            String msg = textFieldMessage.getText();

            textFieldMessage.setText("");

            return msg;
        }

        @Override
        public void setText(String txt) {

            textArea.append(txt + "\n");
        }
    }
}
