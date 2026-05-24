# Mining Maximal High-Utility Itemsets from Uncertain Quantitative Databases

This project implements algorithms for mining maximal high-utility itemsets from uncertain quantitative databases.
It is a pure Java implementation without external libraries (no Gradle/Maven).

## Running the Application

We have provided a convenience script to build and run the application

Simply run the `run.sh` script.
```bash
cd src
chmod +x run.sh # Only needed once
./run.sh data/retail.txt
```

If you encounter permission errors (Linux), run with sudo:

```bash
sudo ./run.sh data/retail.txt
```

## Data Management

The application is configured to look for files in the `data/` directory.

### Dataset Acquisition
You can obtain the necessary datasets from the [SPMF Datasets page](https://www.philippe-fournier-viger.com/spmf/index.php?link=datasets.php).

1.  **Find Datasets**: Visit the link and search for:
    *   **Mushroom**: A standard benchmark dataset.
    *   **Retail**: A dataset containing customer transactions.
    *   **Chess**: A dataset containing chess game moves.
2.  **Download**: Save them as `mushroom.txt` and `retail.txt` and `chess.txt`.
3.  **Install**: Place these files into the `data/` folder in the project root.

### Usage Notes
- Place your input datasets in the `data/` folder.
- Ensure the file names match what you pass to the `run.sh` script (e.g., `data/mushroom.txt`).

## Report (Overleaf)

```
https://www.overleaf.com/read/tyzppvvcjfkr#544e04
```
