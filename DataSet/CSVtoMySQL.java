import java.sql.*;
import java.io.BufferedReader;
import java.io.FileReader;

public class CSVtoMySQL {
    public static void main(String[] args) {
        String jdbcURL = "jdbc:mysql://localhost:3306/MovieDB?useSSL=false";
        String username = "root";  
        String password = "";  // Update if password is set

        String csvFilePath = "movies_initial.csv";
        int batchSize = 20;

        Connection connection = null;

        try {
            connection = DriverManager.getConnection(jdbcURL, username, password);
            connection.setAutoCommit(false);

            String sql = "INSERT INTO movies (imdbID, title, year, rating, runtime, genre, released, director, writer, cast, " +
                         "metacritic, imdbRating, imdbVotes, poster, plot, fullplot, language, country, awards, lastupdated, type) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                         "ON DUPLICATE KEY UPDATE " +
                         "title = VALUES(title), year = VALUES(year), rating = VALUES(rating), runtime = VALUES(runtime), " +
                         "genre = VALUES(genre), released = VALUES(released), director = VALUES(director), writer = VALUES(writer), " +
                         "cast = VALUES(cast), metacritic = VALUES(metacritic), imdbRating = VALUES(imdbRating), " +
                         "imdbVotes = VALUES(imdbVotes), poster = VALUES(poster), plot = VALUES(plot), " +
                         "fullplot = VALUES(fullplot), language = VALUES(language), country = VALUES(country), " +
                         "awards = VALUES(awards), lastupdated = VALUES(lastupdated), type = VALUES(type)";

            PreparedStatement statement = connection.prepareStatement(sql);

            BufferedReader lineReader = new BufferedReader(new FileReader(csvFilePath));
            String lineText;
            int count = 0;

            lineReader.readLine(); // Skip header line

            while ((lineText = lineReader.readLine()) != null) {
                String[] data = lineText.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);

                try {
                    statement.setInt(1, Integer.parseInt(data[0])); // imdbID
                    statement.setString(2, data[1]);  // title
                    statement.setString(3, data[2]);  // year
                    statement.setString(4, data[3]);  // rating
                    statement.setString(5, data[4]);  // runtime
                    statement.setString(6, data[5]);  // genre
                    statement.setString(7, data[6].isEmpty() ? null : data[6]);  // released
                    statement.setString(8, data[7]);  // director
                    statement.setString(9, data[8]);  // writer
                    statement.setString(10, data[9]); // cast
                    statement.setFloat(11, data[10].isEmpty() ? 0 : Float.parseFloat(data[10])); // metacritic
                    statement.setFloat(12, data[11].isEmpty() ? 0 : Float.parseFloat(data[11])); // imdbRating
                    statement.setFloat(13, data[12].isEmpty() ? 0 : Float.parseFloat(data[12])); // imdbVotes
                    statement.setString(14, data[13]); // poster
                    statement.setString(15, data[14]); // plot
                    statement.setString(16, data[15]); // fullplot
                    statement.setString(17, data[16]); // language
                    statement.setString(18, data[17]); // country
                    statement.setString(19, data[18]); // awards
                    statement.setString(20, data[19]); // lastupdated
                    statement.setString(21, data[20]); // type

                    statement.addBatch();

                    if (count % batchSize == 0) {
                        statement.executeBatch();
                        System.out.println("Inserted " + count + " rows...");
                    }

                    count++;
                } catch (Exception e) {
                    System.err.println("Skipping invalid row: " + lineText);
                    e.printStackTrace();
                }
            }

            lineReader.close();
            statement.executeBatch();
            connection.commit();
            System.out.println("Data has been inserted successfully. Total Rows: " + count);

        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (connection != null && !connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
