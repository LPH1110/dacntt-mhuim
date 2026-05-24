package src.mhuim.algo;

import src.mhuim.core.Item;
import src.mhuim.core.Itemset;
import src.mhuim.core.Transaction;
import src.mhuim.core.UncertainDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lớp trừu tượng định nghĩa các phương thức chung cho các thuật toán khai phá tập mục hữu dụng cao không chắc chắn (UHUIM).
 * Cung cấp các phương thức dùng chung như tính toán TWUE và lọc các tập mục cực đại (Maximal HUI).
 */
public abstract class AbstractMiner {

    /**
     * Lấy kích thước không gian tìm kiếm đã tạo ra trong quá trình khai phá (số lượng ứng viên hoặc danh sách).
     * 
     * @return Kích thước không gian tìm kiếm dưới dạng số nguyên lớn (long)
     */
    public abstract long getSearchSpaceSize();

    /**
     * Phương thức khai phá chính, các lớp thuật toán con bắt buộc phải ghi đè (Override).
     * Thực hiện tìm kiếm các tập mục hữu dụng cao không chắc chắn thỏa mãn ngưỡng độ hữu dụng tối thiểu
     * và xác suất xuất hiện tối thiểu.
     * 
     * @param database Cơ sở dữ liệu không chắc chắn đầu vào
     * @param minUtil Ngưỡng độ hữu dụng tối thiểu
     * @param minProb Ngưỡng xác suất xuất hiện tối thiểu
     * @return Danh sách các tập mục hữu dụng cao không chắc chắn cực đại (Maximal HUIs)
     */
    public abstract List<Itemset> mine(UncertainDatabase database, double minUtil, double minProb);

    /**
     * Tính Transaction-Weighted Utility Expected (TWUE) cho từng item đơn trong cơ sở dữ liệu.
     * Hàm dùng chung để ước lượng giới hạn trên độ hữu dụng nhằm cắt tỉa sớm các item không tiềm năng.
     * 
     * @param db Cơ sở dữ liệu không chắc chắn đầu vào
     * @return Bản đồ (Map) ánh xạ từ mã định danh của item đến giá trị TWUE tương ứng
     */
    protected Map<Integer, Double> calculateTWUE(UncertainDatabase db) {
        Map<Integer, Double> twueMap = new HashMap<>();
        for (Transaction t : db.getTransactions()) {
            double transUtility = t.getTransactionExpectedUtility();
            for (Item item : t.getItems()) {
                twueMap.put(item.getId(), twueMap.getOrDefault(item.getId(), 0.0) + transUtility);
            }
        }
        return twueMap;
    }

    /**
     * Lọc ra các tập mục Cực Đại (Maximal HUI) từ danh sách các tập hữu dụng cao tìm được.
     * Một tập X là maximal nếu không tồn tại tập Y nào là tập cha của X mà Y cũng là tập hữu dụng cao.
     * 
     * @param HUIs Danh sách tất cả các tập hữu dụng cao đã tìm thấy
     * @return Danh sách các tập hữu dụng cao cực đại sau khi đã lọc bỏ các tập con
     */
    protected List<Itemset> filterMaximal(List<Itemset> HUIs) {
        List<Itemset> maximalHUIs = new ArrayList<>();
        
        // Sắp xếp giảm dần theo độ dài itemset để ưu tiên xét tập lớn trước
        HUIs.sort((a, b) -> Integer.compare(b.getItemIDs().size(), a.getItemIDs().size()));

        for (Itemset current : HUIs) {
            boolean isMaximal = true;
            for (Itemset maxItemset : maximalHUIs) {
                // Nếu tập current là tập con của một tập maxItemset đã được xác nhận
                if (maxItemset.containsAll(current)) {
                    isMaximal = false;
                    break;
                }
            }
            if (isMaximal) {
                maximalHUIs.add(current);
            }
        }
        
        return maximalHUIs;
    }

    /**
     * Hàm kiểm tra xem luồng thực thi hiện tại có bị ép dừng do quá thời gian (Timeout) hay không.
     * Ném RuntimeException để thoát khỏi các vòng lặp sâu ngay lập tức.
     */
    protected void checkTimeout() {
        if (Thread.currentThread().isInterrupted()) {
            throw new RuntimeException("BỊ ÉP DỪNG DO TIMEOUT");
        }
    }
}