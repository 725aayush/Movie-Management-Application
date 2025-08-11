import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WatchList extends JFrame {

    private DefaultTableModel tableModel;
    private JTable table;

    public WatchList() {
        setTitle("Movie List App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); // Center the frame
        setLayout(new BorderLayout());

        // Navigation Bar (Top Panel with Back Button)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.BLUE);
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> navigateToHomePage());
        JLabel titleLabel = new JLabel("Watchlist");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);

        // Table Model
        tableModel = new DefaultTableModel(new Object[]{"Movie Title", "Action"}, 0);
        table = new JTable(tableModel);

        // Load movies from the database into the table
        loadWatchlist();

        // Table Configuration
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(1).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(1).setCellEditor(new ButtonEditor(new JCheckBox(), tableModel));

        // Scroll Pane
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Add Movie Button
        JButton addMovieButton = new JButton("Add Movie");
        addMovieButton.addActionListener(e -> {
            String newMovie = JOptionPane.showInputDialog(this, "Enter movie title:");
            if (newMovie != null && !newMovie.trim().isEmpty()) {
                addMovieToTable(newMovie);
            }
        });
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addMovieButton);
        add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        setVisible(true);
    }

    private void loadWatchlist() {
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("SELECT movie_title FROM watchlist")) {
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                tableModel.addRow(new Object[]{resultSet.getString("movie_title"), "Add to Watched"});
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void addMovieToTable(String movieTitle) {
        tableModel.addRow(new Object[]{movieTitle, "Add to Watched"});
        // Add the movie to the watchlist table in the database
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("INSERT INTO watchlist (movie_title, imdbID) VALUES (?, ?)")) {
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
        this.dispose(); // Close current frame
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WatchList());
    }
}

// Button Renderer for Table Cell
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

// Button Editor for Table Cell
class ButtonEditor extends DefaultCellEditor {
    private JButton button;
    private String label;
    private boolean isPushed;
    private DefaultTableModel tableModel;

    public ButtonEditor(JCheckBox checkBox, DefaultTableModel tableModel) {
        super(checkBox);
        this.tableModel = tableModel;
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fireEditingStopped();
            }
        });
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
            handleAddToWatched(movieTitle);
        }
        isPushed = false;
        return label;
    }

    private void handleAddToWatched(String movieTitle) {
        String imdbID = fetchImdbIDForMovie(movieTitle);
        // Add the movie to the watched_movies table and remove it from the watchlist table
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement deleteStmt = connection.prepareStatement("DELETE FROM watchlist WHERE movie_title = ?");
             PreparedStatement insertStmt = connection.prepareStatement("INSERT INTO watched_movies (movie_title, imdbID) VALUES (?, ?)")) {

            // Delete from watchlist
            deleteStmt.setString(1, movieTitle);
            deleteStmt.executeUpdate();

            // Insert into watched_movies
            insertStmt.setString(1, movieTitle);
            insertStmt.setString(2, imdbID);
            insertStmt.executeUpdate();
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
