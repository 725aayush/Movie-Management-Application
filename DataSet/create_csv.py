import csv

# Data to be written to the CSV
movies = [
    ["title", "genre", "release_year", "director", "imdb_rating", "star_cast"],
    ["The Godfather", "Crime, Drama", 1972, "Francis Ford Coppola", 9.2, "Marlon Brando, Al Pacino, James Caan"],
    ["Star Wars: Episode IV - A New Hope", "Action, Adventure, Fantasy", 1977, "George Lucas", 8.6, "Mark Hamill, Harrison Ford, Carrie Fisher"]
]

# Create CSV file
with open('movies.csv', 'w', newline='') as file:
    writer = csv.writer(file)
    writer.writerows(movies)
