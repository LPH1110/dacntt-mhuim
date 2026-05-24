package src.mhuim.experiments;

import src.mhuim.algo.AbstractMiner;
import src.mhuim.core.Itemset;
import src.mhuim.core.UncertainDatabase;

import java.util.List;
import java.util.concurrent.*;

public class BenchmarkExperiment {

    // Lớp chứa kết quả báo cáo
    public static class ExperimentResult {
        public String algorithmName;
        public boolean isSuccess;
        public long runtimeMs;
        public int huiCount;
        public String statusMessage;

        public void printReport() {
            System.out.println("--------------------------------------------------");
            System.out.println("Thuật toán   : " + algorithmName);
            System.out.println("Trạng thái   : " + (isSuccess ? "THÀNH CÔNG" : "THẤT BẠI"));
            System.out.println("Thời gian    : " + (isSuccess ? runtimeMs + " ms" : "N/A"));
            System.out.println("Số tập MHUI   : " + (isSuccess ? huiCount : "N/A"));
            System.out.println("Ghi chú      : " + statusMessage);
            System.out.println("--------------------------------------------------");
        }
    }

    /**
     * Hàm chạy thực nghiệm có kiểm soát thời gian.
     * * @param miner Thuật toán cần chạy (Levelwise hoặc Depthfirst)
     * @param db Cơ sở dữ liệu
     * @param minUtil Ngưỡng độ hữu dụng
     * @param minProb Ngưỡng xác suất
     * @param timeoutMs Thời gian tối đa cho phép (tính bằng mili-giây)
     * @return Báo cáo kết quả
     */
    public static ExperimentResult run(AbstractMiner miner, UncertainDatabase db, 
                                       double minUtil, double minProb, long timeoutMs) {
        
        ExperimentResult result = new ExperimentResult();
        result.algorithmName = miner.getClass().getSimpleName();

        // Tạo một luồng thực thi riêng biệt
        ExecutorService executor = Executors.newSingleThreadExecutor();
        
        // Định nghĩa công việc cần làm
        Callable<List<Itemset>> task = () -> {
            return miner.mine(db, minUtil, minProb);
        };

        Future<List<Itemset>> future = executor.submit(task);
        long startTime = System.currentTimeMillis();

        try {
            // Luồng chính sẽ đợi kết quả ở đây, tối đa là timeoutMs
            List<Itemset> huis = future.get(timeoutMs, TimeUnit.MILLISECONDS);
            
            // Nếu chạy xong trước thời gian timeout
            long endTime = System.currentTimeMillis();
            result.isSuccess = true;
            result.runtimeMs = endTime - startTime;
            result.huiCount = huis.size();
            result.statusMessage = "Hoàn thành trong thời gian cho phép.";

        } catch (TimeoutException e) {
            // BỊ QUÁ GIỜ (TIMEOUT)
            future.cancel(true); // Ép dừng thuật toán đang chạy
            result.isSuccess = false;
            result.statusMessage = "TIMEOUT: Thuật toán vượt quá ngưỡng " + timeoutMs + " ms.";
            
        } catch (OutOfMemoryError | ExecutionException e) {
            // BỊ TRÀN RAM (OUT OF MEMORY) HOẶC LỖI KHÁC
            result.isSuccess = false;
            result.statusMessage = "LỖI HỆ THỐNG / TRÀN RAM: " + e.getMessage();
            
        } catch (InterruptedException e) {
            result.isSuccess = false;
            result.statusMessage = "Bị ngắt đột ngột.";
        } finally {
            // Đóng luồng
            executor.shutdownNow(); 
            // Gọi Garbage Collector để dọn dẹp RAM cho thuật toán tiếp theo
            System.gc(); 
        }

        return result;
    }
}