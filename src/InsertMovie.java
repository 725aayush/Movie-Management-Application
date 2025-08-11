import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InsertMovie {
    
    private static final String INSERT_MOVIE_QUERY = "INSERT INTO movie_table (title, genre, release_year, director, imdb_rating, star_cast) VALUES (?, ?, ?, ?, ?, ?)";
    
    public static void insertMovie(String title, String genre, int releaseYear, String director, double imdbRating, String starCast) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(INSERT_MOVIE_QUERY)) {
            
            preparedStatement.setString(1, title);
            preparedStatement.setString(2, genre);
            preparedStatement.setInt(3, releaseYear);
            preparedStatement.setString(4, director);
            preparedStatement.setDouble(5, imdbRating);
            preparedStatement.setString(6, starCast);
            
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Movie added successfully!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        // Example usage
        insertMovie("Inception", "Sci-Fi", 2010, "Christopher Nolan", 8.8, "Leonardo DiCaprio, Joseph Gordon-Levitt, Ellen Page");
    }
}
