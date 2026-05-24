import pandas as pd
import matplotlib.pyplot as plt
import sys
import os

EXPERIMENT_DIR = "./mhuim/experiments/results/"

class ExperimentPlotter:
    def __init__(self, timeout_threshold_ms=60000):
        self.timeout_threshold = timeout_threshold_ms
        # Thiết lập style chung cho đồ thị đẹp hơn
        plt.style.use('seaborn-v0_8-whitegrid')

    def plot_runtime(self, csv_file="benchmark_results.csv"):
        if not os.path.exists(csv_file):
            print(f"[Skip] Không tìm thấy {csv_file}")
            return

        df = pd.read_csv(csv_file)
        # Xử lý Timeout
        df.loc[df['Status'] != 'Success', 'Runtime_ms'] = self.timeout_threshold

        plt.figure(figsize=(10, 6))
        for algo in df['Algorithm'].unique():
            df_algo = df[df['Algorithm'] == algo].sort_values('MinUtil')
            plt.plot(df_algo['MinUtil'], df_algo['Runtime_ms'], 
                     marker='o' if algo == 'Depthfirst' else 's', 
                     linewidth=2.5, label=algo)

        plt.axhline(y=self.timeout_threshold, color='red', linestyle='--', alpha=0.6, label='Timeout (60s)')
        plt.gca().invert_xaxis() # Lật ngược trục X vì minUtil giảm dần

        plt.xlabel('Ngưỡng Utility Tối thiểu (minUtil)', fontsize=12, fontweight='bold')
        plt.ylabel('Thời gian chạy (ms)', fontsize=12, fontweight='bold')
        plt.title('Thực nghiệm 1: So sánh Thời gian chạy (Runtime)', fontsize=14, pad=15)
        plt.legend(fontsize=11)
        plt.tight_layout()
        
        out_file = EXPERIMENT_DIR + "chart_1_runtime.png"
        plt.savefig(out_file, dpi=300)
        print(f"[OK] Đã xuất biểu đồ Runtime: {out_file}")
        plt.close()

    def plot_pruning(self, csv_file="pruning_results.csv"):
        if not os.path.exists(csv_file):
            print(f"[Skip] Không tìm thấy {csv_file}")
            return

        df = pd.read_csv(csv_file)
        # Lọc bỏ các dòng bị lỗi/timeout (SearchSpaceSize = -1)
        df = df[df['SearchSpaceSize'] > 0]

        plt.figure(figsize=(10, 6))
        for algo in df['Algorithm'].unique():
            df_algo = df[df['Algorithm'] == algo].sort_values('MinUtil')
            plt.plot(df_algo['MinUtil'], df_algo['SearchSpaceSize'], 
                     marker='o' if algo == 'Depthfirst' else 's', 
                     linewidth=2.5, label=algo)

        plt.gca().invert_xaxis()
        plt.yscale('log') # QUAN TRỌNG: Dùng thang đo Logarit cho trục Y

        plt.xlabel('Ngưỡng Utility Tối thiểu (minUtil)', fontsize=12, fontweight='bold')
        plt.ylabel('Không gian tìm kiếm (Số lượng Ứng viên/Danh sách)', fontsize=12, fontweight='bold')
        plt.title('Thực nghiệm 2: Sức mạnh Cắt tỉa (Pruning Power)', fontsize=14, pad=15)
        plt.legend(fontsize=11)
        plt.tight_layout()
        
        out_file = EXPERIMENT_DIR + "chart_2_pruning.png"
        plt.savefig(out_file, dpi=300)
        print(f"[OK] Đã xuất biểu đồ Pruning: {out_file}")
        plt.close()

    def plot_density(self, csv_file="density_results.csv"):
        if not os.path.exists(csv_file):
            print(f"[Skip] Không tìm thấy {csv_file}")
            return

        df = pd.read_csv(csv_file)
        df.loc[df['Status'] != 'Success', 'Runtime_ms'] = self.timeout_threshold

        # Tạo subplot 1 hàng 2 cột
        fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(14, 6))

        datasets = df['Dataset'].unique()
        
        # 1. Vẽ đồ thị cho Dataset Thưa (Sparse)
        sparse_name = datasets[0] if len(datasets) > 0 else "Sparse"
        df_sparse = df[df['Dataset'] == sparse_name] if len(datasets) > 0 else pd.DataFrame()
        
        if not df_sparse.empty:
            for algo in df_sparse['Algorithm'].unique():
                df_algo = df_sparse[df_sparse['Algorithm'] == algo].sort_values('Percentage')
                ax1.plot(df_algo['Percentage'], df_algo['Runtime_ms'], 
                         marker='o' if algo == 'Depthfirst' else 's', 
                         linewidth=2.5, label=algo)
            ax1.axhline(y=self.timeout_threshold, color='red', linestyle='--', alpha=0.6, label='Timeout (60s)')
            ax1.set_title(f'Dataset Thưa ({sparse_name})', fontsize=12, fontweight='bold')
            ax1.set_xlabel('Tỷ lệ minUtil (%)', fontsize=11)
            ax1.set_ylabel('Thời gian chạy (ms) [Log Scale]', fontsize=11)
            ax1.set_yscale('log')
            ax1.invert_xaxis()
            ax1.legend(fontsize=10)

        # 2. Vẽ đồ thị cho Dataset Đặc (Dense)
        dense_name = datasets[1] if len(datasets) > 1 else "Dense"
        df_dense = df[df['Dataset'] == dense_name] if len(datasets) > 1 else pd.DataFrame()
        
        if not df_dense.empty:
            for algo in df_dense['Algorithm'].unique():
                df_algo = df_dense[df_dense['Algorithm'] == algo].sort_values('Percentage')
                ax2.plot(df_algo['Percentage'], df_algo['Runtime_ms'], 
                         marker='o' if algo == 'Depthfirst' else 's', 
                         linewidth=2.5, label=algo)
            ax2.axhline(y=self.timeout_threshold, color='red', linestyle='--', alpha=0.6, label='Timeout (60s)')
            ax2.set_title(f'Dataset Đặc ({dense_name})', fontsize=12, fontweight='bold')
            ax2.set_xlabel('Tỷ lệ minUtil (%)', fontsize=11)
            ax2.set_ylabel('Thời gian chạy (ms) [Log Scale]', fontsize=11)
            ax2.set_yscale('log')
            ax2.invert_xaxis()
            ax2.legend(fontsize=10)

        plt.suptitle('Thực nghiệm 3: Độ nhạy với Mật độ Dữ liệu (Thưa vs Đặc)', fontsize=14, fontweight='bold', y=0.98)
        plt.tight_layout()
        
        out_file = EXPERIMENT_DIR + "chart_3_density.png"
        plt.savefig(out_file, dpi=300)
        print(f"[OK] Đã xuất biểu đồ Density: {out_file}")
        plt.close()

if __name__ == "__main__":
    plotter = ExperimentPlotter(timeout_threshold_ms=60000)
    print("\n--- BẮT ĐẦU VẼ BIỂU ĐỒ (PYTHON) ---")
    plotter.plot_runtime("./mhuim/experiments/results/benchmark_results.csv")
    plotter.plot_pruning("./mhuim/experiments/results/pruning_results.csv")
    plotter.plot_density("./mhuim/experiments/results/density_results.csv")
    print("--- HOÀN TẤT VẼ BIỂU ĐỒ ---\n")