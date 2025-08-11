import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class WatchedList extends JFrame {

    private DefaultTableModel tableModel;
    private JTable table;

    public WatchedList() {
        setTitle("Movie List App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.BLUE);
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> navigateToHomePage());
        JLabel titleLabel = new JLabel("Watched Movies");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Watched Movies", createMovieListPanel("watched_movies"));
        tabbedPane.addTab("Watchlist", createMovieListPanel("watchlist"));

        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createMovieListPanel(String listType) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        tableModel = new DefaultTableModel(new Object[]{"Movie Title", "Action"}, 0);
        table = new JTable(tableModel);

        loadMovies(listType);

        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(1).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(1).setCellEditor(new ButtonEditor(new JCheckBox(), tableModel, listType, table));

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        if ("watchlist".equals(listType)) {
            JButton addMovieButton = new JButton("Add Movie");
            addMovieButton.addActionListener(e -> {
                String newMovie = JOptionPane.showInputDialog(this, "Enter movie title:");
                if (newMovie != null && !newMovie.trim().isEmpty()) {
                    addMovieToTable(newMovie, listType);
                }
            });
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(addMovieButton);
            panel.add(buttonPanel, BorderLayout.SOUTH);
        }

        return panel;
    }

    private void loadMovies(String listType) {
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("SELECT movie_title FROM " + listType)) {
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                tableModel.addRow(new Object[]{resultSet.getString("movie_title"), listType.equals("watchlist") ? "Add to Watched" : "Remove"});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void addMovieToTable(String movieTitle, String listType) {
        tableModel.addRow(new Object[]{movieTitle, "Add to Watched"});
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("INSERT INTO " + listType + " (movie_title, imdbID) VALUES (?, ?)")) {
            statement.setString(1, movieTitle);
            statement.setString(2, fetchImdbIDForMovie(movieTitle));
            statement.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private String fetchImdbIDForMovie(String movie) {
        String imdbID = "";
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("SELECT imdbID FROM movies WHERE title = ?")) {
            statement.setString(1, movie);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                imdbID = resultSet.getString("imdbID");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return imdbID;
    }

    private void navigateToHomePage() {
        new HomePage();
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WatchedList::new);
    }
}

// Button Renderer
class ButtonRenderer extends JButton implements TableCellRenderer {
    public ButtonRenderer() {
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        setText((value == null) ? "" : value.toString());
        return this;
    }
}

// Button Editor
class ButtonEditor extends DefaultCellEditor {
    private final JButton button;
    private String label;
    private boolean isPushed;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final String listType;

    public ButtonEditor(JCheckBox checkBox, DefaultTableModel tableModel, String listType, JTable table) {
        super(checkBox);
        this.tableModel = tableModel;
        this.listType = listType;
        this.table = table;
        this.button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> fireEditingStopped());
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        label = (value == null) ? "" : value.toString();
        button.setText(label);
        isPushed = true;
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        if (isPushed) {
            String movieTitle = (String) tableModel.getValueAt(table.getSelectedRow(), 0);
            handleButtonClick(movieTitle);
        }
        isPushed = false;
        return label;
    }

    private void handleButtonClick(String movieTitle) {
        String imdbID = fetchImdbIDForMovie(movieTitle);
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "")) {
            if ("watchlist".equals(listType)) {
                PreparedStatement deleteStmt = connection.prepareStatement("DELETE FROM watchlist WHERE movie_title = ?");
                PreparedStatement insertStmt = connection.prepareStatement("INSERT INTO watched_movies (movie_title, imdbID) VALUES (?, ?)");
                deleteStmt.setString(1, movieTitle);
                deleteStmt.executeUpdate();
                insertStmt.setString(1, movieTitle);
                insertStmt.setString(2, imdbID);
                insertStmt.executeUpdate();
                tableModel.removeRow(table.getSelectedRow());
            } else if ("watched_movies".equals(listType)) {
                PreparedStatement deleteStmt = connection.prepareStatement("DELETE FROM watched_movies WHERE movie_title = ?");
                deleteStmt.setString(1, movieTitle);
                deleteStmt.executeUpdate();
                tableModel.removeRow(table.getSelectedRow());
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private String fetchImdbIDForMovie(String movie) {
        String imdbID = "";
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("SELECT imdbID FROM movies WHERE title = ?")) {
            statement.setString(1, movie);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                imdbID = resultSet.getString("imdbID");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return imdbID;
    }

    @Override
    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }

    @Override
    protected void fireEditingStopped() {
        super.fireEditingStopped();
    }
}

class HomePage extends JFrame {
    public HomePage() {
        setTitle("Home Page");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        JLabel homeLabel = new JLabel("Welcome to the Home Page", JLabel.CENTER);
        homeLabel.setFont(new Font("Arial", Font.BOLD, 24));

        add(homeLabel);

        setVisible(true);
    }
}
