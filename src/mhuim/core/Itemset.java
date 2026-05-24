package src.mhuim.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Lớp đại diện cho một tập mục (Itemset) được khai phá từ cơ sở dữ liệu.
 * Lưu trữ danh sách các mã định danh của item, cùng với các thông số độ hữu dụng kỳ vọng (expected utility)
 * và độ hỗ trợ kỳ vọng (expected support) của tập mục đó.
 */
public class Itemset {
    private final List<Integer> itemIDs;
    private double expectedUtility;
    private double expectedSupport; 

    /**
     * Khởi tạo một đối tượng Itemset với danh sách các mã định danh.
     * Danh sách đầu vào sẽ được sao chép và tự động sắp xếp tăng dần.
     * 
     * @param itemIDs Danh sách các mã định danh của các item trong tập mục
     */
    public Itemset(List<Integer> itemIDs) {
        this.itemIDs = new ArrayList<>(itemIDs);
        Collections.sort(this.itemIDs);
        this.expectedUtility = 0.0;
        this.expectedSupport = 0.0;
    }

    /**
     * Lấy danh sách các mã định danh của các item trong tập mục.
     * 
     * @return Danh sách mã định danh của các item dưới dạng số nguyên
     */
    public List<Integer> getItemIDs() {
        return itemIDs;
    }

    /**
     * Lấy độ hữu dụng kỳ vọng (expected utility) của tập mục.
     * 
     * @return Giá trị độ hữu dụng kỳ vọng
     */
    public double getExpectedUtility() {
        return expectedUtility;
    }

    /**
     * Thiết lập độ hữu dụng kỳ vọng (expected utility) cho tập mục.
     * 
     * @param expectedUtility Giá trị độ hữu dụng kỳ vọng mới
     */
    public void setExpectedUtility(double expectedUtility) {
        this.expectedUtility = expectedUtility;
    }

    /**
     * Lấy độ hỗ trợ kỳ vọng (expected support) của tập mục.
     * 
     * @return Giá trị độ hỗ trợ kỳ vọng (tương ứng với xác suất xuất hiện của tập mục)
     */
    public double getExpectedSupport() {
        return expectedSupport;
    }

    /**
     * Thiết lập độ hỗ trợ kỳ vọng (expected support) cho tập mục.
     * 
     * @param expectedSupport Giá trị độ hỗ trợ kỳ vọng mới
     */
    public void setExpectedSupport(double expectedSupport) {
        this.expectedSupport = expectedSupport;
    }

    /**
     * So sánh xem tập mục hiện tại có chứa toàn bộ tập con (subset) được truyền vào hay không.
     * Thường được sử dụng để kiểm tra tính cực đại (Maximal HUI).
     * 
     * @param subset Tập mục con cần kiểm tra
     * @return true nếu tập mục hiện tại chứa toàn bộ các item của subset, ngược lại trả về false
     */
    public boolean containsAll(Itemset subset) {
        return this.itemIDs.containsAll(subset.getItemIDs());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Itemset itemset = (Itemset) o;
        return Objects.equals(itemIDs, itemset.itemIDs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(itemIDs);
    }

    @Override
    public String toString() {
        return "Itemset" + itemIDs + " [EU=" + expectedUtility + ", ES=" + expectedSupport + "]";
    }
}