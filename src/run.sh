#!/bin/bash
set -euo pipefail

# Kiểm tra tham số đầu vào
if [ $# -eq 0 ]; then
    echo "Usage: ./run.sh <raw_dataset_path>"
    echo "Example: ./run.sh data/retail.txt"
    exit 1
fi

RAW_DATASET=$1

echo "================================================="
echo "       MHUIM AUTOMATED RESEARCH PIPELINE         "
echo "================================================="

echo "[1/4] Dọn dẹp môi trường cũ..."
rm -rf out
mkdir -p out
# Xóa các file CSV và ảnh cũ để tránh nhầm lẫn dữ liệu
# rm -f mhuim/experiments/results/*.csv *.png

echo "[2/4] Biên dịch mã nguồn Java..."
javac -sourcepath .. -d out $(find mhuim -name '*.java')

echo "[3/4] Chạy Thực nghiệm trong Java (Quá trình này có thể mất vài phút)..."
# Chạy class Main. Kết quả CSV sẽ tự động sinh ra ở thư mục mhuim/experiments/results/.
java -cp out Main "$RAW_DATASET"

echo "[4/4] Gọi Python để vẽ biểu đồ..."
# Kiểm tra xem máy đã cài thư viện pandas, matplotlib chưa
if ! python3 -c "import pandas, matplotlib" &> /dev/null; then
    echo "⚠️ BỎ QUA BƯỚC VẼ BIỂU ĐỒ!"
    echo "Nguyên nhân: Máy tính chưa cài thư viện Python yêu cầu."
    echo "Hãy chạy lệnh sau để cài đặt: pip install pandas matplotlib"
else
    # Chạy script Python vẽ hình
    python3 plot_experiments.py
fi

echo "================================================="
echo " 🎉 PIPELINE HOÀN TẤT THÀNH CÔNG!"
echo " 📂 Các file kết quả đã được lưu tại thư mục hiện tại:"
ls -lh mhuim/experiments/results/*.csv *.png 2>/dev/null"
echo "================================================="