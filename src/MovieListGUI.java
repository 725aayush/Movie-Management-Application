import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class MovieListGUI extends JFrame {
    private JTable movieTable;
    private DefaultTableModel model;

    public MovieListGUI() {
        setTitle("MOVIEZZ - Top 100 Movies on IMDB");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Navigation Bar (Top Panel with Back Button)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.BLUE);
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> navigateToHomePage());
        JLabel titleLabel = new JLabel("MOVIEZZ - Top 100 Movies on IMDB");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(titleLabel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Create the table
        String[] columnNames = {"Title", "Year", "Director", "IMDB Rating", "Add to Watchlist", "Add to Watched"};
        model = new DefaultTableModel(columnNames, 0);
        movieTable = new JTable(model);

        // Customize the table appearance
        movieTable.setGridColor(Color.LIGHT_GRAY);
        movieTable.setRowHeight(30); // Adjust row height as needed
        movieTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Add custom renderers and editors for buttons
        movieTable.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
        movieTable.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox(), "Add to Watchlist"));

        movieTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        movieTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox(), "Add to Watched"));

        // Load movies from the database and populate the table
        loadMoviesFromDatabase();

        // Set up scroll pane
        JScrollPane scrollPane = new JScrollPane(movieTable);
        add(scrollPane, BorderLayout.CENTER);

        setVisible(true);
    }

    // Navigation method to go back to the home page
    private void navigateToHomePage() {
        new HomePage();
        this.dispose(); // Close current frame
    }

    // Custom renderer for buttons
    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // Custom editor for buttons
    private class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isClicked;

        public ButtonEditor(JCheckBox checkBox, String label) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            this.label = label;

            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    fireEditingStopped();
                    int row = movieTable.getSelectedRow();
                    if (label.equals("Add to Watchlist")) {
                        addToWatchlist(row);
                    } else if (label.equals("Add to Watched")) {
                        addToWatched(row);
                    }
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            button.setText((value == null) ? "" : value.toString());
            isClicked = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            isClicked = false;
            return button.getText();
        }

        @Override
        public boolean stopCellEditing() {
            isClicked = false;
            return super.stopCellEditing();
        }

        private void addToWatchlist(int row) {
            String title = (String) model.getValueAt(row, 0);
            String imdbID = fetchImdbIDForMovie(title);
            try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
                 PreparedStatement statement = connection.prepareStatement("INSERT INTO watchlist (movie_title, imdbID) VALUES (?, ?)")) {
                statement.setString(1, title);
                statement.setString(2, imdbID);
                statement.executeUpdate();
                JOptionPane.showMessageDialog(null, title + " added to Watchlist.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        private void addToWatched(int row) {
            String title = (String) model.getValueAt(row, 0);
            String imdbID = fetchImdbIDForMovie(title);
            try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
                 PreparedStatement statement = connection.prepareStatement("INSERT INTO watched_movies (movie_title, imdbID) VALUES (?, ?)")) {
                statement.setString(1, title);
                statement.setString(2, imdbID);
                statement.executeUpdate();
                JOptionPane.showMessageDialog(null, title + " added to Watched List.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        private String fetchImdbIDForMovie(String title) {
            String imdbID = "";
            try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
                 PreparedStatement statement = connection.prepareStatement("SELECT imdbID FROM movies WHERE title = ?")) {
                statement.setString(1, title);
                ResultSet resultSet = statement.executeQuery();
                if (resultSet.next()) {
                    imdbID = resultSet.getString("imdbID");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return imdbID;
        }
    }

    // Method to load movies from the database and populate the table
    private void loadMoviesFromDatabase() {
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("SELECT title, year, director, imdbRating FROM movies ORDER BY imdbRating DESC LIMIT 100");
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String title = resultSet.getString("title");
                String year = resultSet.getString("year");
                String director = resultSet.getString("director");
                double imdbRating = resultSet.getDouble("imdbRating");
                model.addRow(new Object[]{title, year, director, imdbRating, "Add to Watchlist", "Add to Watched"});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MovieListGUI::new);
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
