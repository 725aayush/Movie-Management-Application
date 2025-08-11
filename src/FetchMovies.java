import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FetchMovies {
    
    private static final String SELECT_MOVIES_QUERY = "SELECT * FROM movie_table";
    
    public static void fetchMovies() {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(SELECT_MOVIES_QUERY)) {
            
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String title = resultSet.getString("title");
                String genre = resultSet.getString("genre");
                int releaseYear = resultSet.getInt("release_year");
                String director = resultSet.getString("director");
                double imdbRating = resultSet.getDouble("imdb_rating");
                String starCast = resultSet.getString("star_cast");
                
                System.out.println("ID: " + id + ", Title: " + title + ", Genre: " + genre + ", Year: " + releaseYear);
                System.out.println("Director: " + director + ", IMDb Rating: " + imdbRating + ", Star Cast: " + starCast);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        // Fetch and display all movies
        fetchMovies();
    }
}
