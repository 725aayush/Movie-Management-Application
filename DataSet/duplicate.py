import pandas as pd
import numpy as np

data = pd.read_csv('movies_initial.csv')

data.duplicated().sum()