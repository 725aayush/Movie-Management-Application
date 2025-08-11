import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovieRecommendation extends JFrame {

    private JList<String> genresList;
    private JPanel recommendationsPanel;
    private JPanel movieDetailsPanel;
    private JPanel watchlistPanel;
    private JPanel watchedMoviesPanel;
    private List<String> currentGenreMovies; // List to hold movies of the selected genre

    public MovieRecommendation() {
        setTitle("Movie Recommendations");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); // Center the frame

        // Top Panel (Header)
        JPanel topPanel = new JPanel();
        topPanel.setBackground(Color.BLUE);
        JLabel titleLabel = new JLabel("Movie Recommendations");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));

        // Home Button
        JButton homeButton = new JButton("Home");
        homeButton.addActionListener(e -> navigateToHomePage());
        topPanel.add(homeButton);
        topPanel.add(titleLabel);

        // Left Panel (Genres List)
        JPanel leftPanel = new JPanel(new BorderLayout());
        String[] genres = {"Action", "Comedy", "Drama", "Fantasy", "Horror", "Romance", "Sci-Fi", "Thriller"};
        genresList = new JList<>(genres);
        genresList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        genresList.addListSelectionListener(e -> updateRecommendations());
        JScrollPane genresScrollPane = new JScrollPane(genresList);
        leftPanel.add(genresScrollPane, BorderLayout.CENTER);

        // Center Panel (Recommendations)
        recommendationsPanel = new JPanel(new GridLayout(0, 2, 10, 10)); // 2 columns, variable rows
        JScrollPane recommendationsScrollPane = new JScrollPane(recommendationsPanel);
        recommendationsScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        recommendationsScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // Right Panel (Movie Details)
        movieDetailsPanel = new JPanel();
        movieDetailsPanel.setLayout(new BoxLayout(movieDetailsPanel, BoxLayout.Y_AXIS));
        movieDetailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Watchlist Button
        JButton watchlistButton = new JButton("View Watchlist");
        watchlistButton.addActionListener(e -> displayWatchlist());

        // Watched Movies Button
        JButton watchedButton = new JButton("View Watched Movies");
        watchedButton.addActionListener(e -> displayWatchedMovies());

        movieDetailsPanel.add(watchlistButton);
        movieDetailsPanel.add(watchedButton);

        // Main Frame Layout
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(leftPanel, BorderLayout.WEST);
        add(recommendationsScrollPane, BorderLayout.CENTER);
        add(movieDetailsPanel, BorderLayout.EAST);

        setVisible(true);
    }

    private void updateRecommendations() {
        String selectedGenre = genresList.getSelectedValue();
        if (selectedGenre != null) {
            recommendationsPanel.removeAll();
            currentGenreMovies = getMoviesByGenre(selectedGenre);
            for (String movie : currentGenreMovies) {
                JButton movieButton = new JButton(movie);
                movieButton.addActionListener(e -> displayMovieDetails(movie));
                recommendationsPanel.add(movieButton);
            }
            recommendationsPanel.revalidate();
            recommendationsPanel.repaint();
        }
    }

    private List<String> getMoviesByGenre(String genre) {
        List<String> movies = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("SELECT title FROM movies WHERE genre LIKE ? LIMIT 100")) {
            statement.setString(1, "%" + genre + "%");
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                movies.add(resultSet.getString("title"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return movies;
    }

    private void displayMovieDetails(String movie) {
        movieDetailsPanel.removeAll();

        JLabel movieTitle = new JLabel(movie);
        JLabel movieDescription = new JLabel("<html><p>Description for: " + movie + "</p></html>");
        JButton addToWatchlistButton = new JButton("Add to Watchlist");
        JButton addToWatchedButton = new JButton("Add to Watched");

        addToWatchlistButton.addActionListener(e -> handleMovieAddition(movie, "watchlist"));
        addToWatchedButton.addActionListener(e -> handleMovieAddition(movie, "watched_movies"));

        movieDetailsPanel.add(movieTitle);
        movieDetailsPanel.add(movieDescription);
        movieDetailsPanel.add(addToWatchlistButton);
        movieDetailsPanel.add(addToWatchedButton);
        movieDetailsPanel.revalidate();
        movieDetailsPanel.repaint();
    }

    private void handleMovieAddition(String movie, String listType) {
        String imdbID = fetchImdbIDForMovie(movie); // Get the IMDb ID
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement checkStmt = connection.prepareStatement("SELECT COUNT(*) FROM " + listType + " WHERE imdbID = ?");
             PreparedStatement insertStmt = connection.prepareStatement("INSERT INTO " + listType + " (movie_title, imdbID) VALUES (?, ?)")) {

            // Check if the movie already exists in the list
            checkStmt.setString(1, imdbID);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                System.out.println("Movie already exists in " + listType);
                return; // Exit if the movie already exists
            }

            // Insert the movie if it doesn't exist
            insertStmt.setString(1, movie);
            insertStmt.setString(2, imdbID);
            insertStmt.executeUpdate();
            System.out.println("Movie added to " + listType);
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

    private void displayWatchlist() {
        watchlistPanel = new JPanel(new GridLayout(0, 1));
        List<String> watchlist = getMoviesFromList("watchlist");
        for (String movie : watchlist) {
            JLabel movieLabel = new JLabel(movie);
            watchlistPanel.add(movieLabel);
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(watchlistPanel), "Watchlist", JOptionPane.INFORMATION_MESSAGE);
    }

    private void displayWatchedMovies() {
        watchedMoviesPanel = new JPanel(new GridLayout(0, 1));
        List<String> watchedMovies = getMoviesFromList("watched_movies");
        for (String movie : watchedMovies) {
            JLabel movieLabel = new JLabel(movie);
            watchedMoviesPanel.add(movieLabel);
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(watchedMoviesPanel), "Watched Movies", JOptionPane.INFORMATION_MESSAGE);
    }

    private List<String> getMoviesFromList(String listType) {
        List<String> movies = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/MovieDB", "root", "");
             PreparedStatement statement = connection.prepareStatement("SELECT movie_title FROM " + listType)) {
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                movies.add(resultSet.getString("movie_title"));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return movies;
    }

    private void navigateToHomePage() {
        new HomePage();
        this.dispose(); // Close current frame
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MovieRecommendation::new);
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
