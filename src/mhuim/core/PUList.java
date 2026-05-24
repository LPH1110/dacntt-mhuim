package src.mhuim.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Lớp đại diện cho Danh sách độ hữu dụng tiềm năng (Potential Utility List - PUList, trước đây là UtilityList).
 * Cấu trúc dữ liệu này lưu trữ thông tin về độ hữu dụng thực tế, độ hữu dụng kỳ vọng, xác suất
 * và độ hữu dụng kỳ vọng còn lại của một tập mục (itemset) trên toàn bộ cơ sở dữ liệu.
 */
public class PUList {
    private final Integer itemsetID;
    private final List<Element> elements;
    
    private double totalExpectedUtility; 
    private double totalProbability;
    private double totalRemainingExpectedUtility;

    /**
     * Khởi tạo một đối tượng PUList mới cho một tập mục (itemset) xác định.
     * 
     * @param itemsetID Mã định danh của tập mục (hoặc item cuối cùng trong tập mục)
     */
    public PUList(Integer itemsetID) {
        this.itemsetID = itemsetID;
        this.elements = new ArrayList<>();
        this.totalExpectedUtility = 0.0;
        this.totalProbability = 0.0;
        this.totalRemainingExpectedUtility = 0.0;
    }

    /**
     * Thêm một phần tử (Element) vào danh sách và cộng dồn các giá trị độ hữu dụng kỳ vọng,
     * xác suất và độ hữu dụng kỳ vọng còn lại.
     * 
     * @param element Phần tử biểu diễn thông tin của tập mục trong một giao dịch cụ thể
     */
    public void addElement(Element element) {
        this.elements.add(element);
        this.totalExpectedUtility += element.expectedUtility;
        this.totalProbability += element.probability;
        this.totalRemainingExpectedUtility += element.remainingExpectedUtility;
    }

    /**
     * Lấy mã định danh của tập mục sở hữu danh sách này.
     * 
     * @return Mã định danh dưới dạng số nguyên
     */
    public Integer getItemsetID() { return itemsetID; }

    /**
     * Lấy danh sách toàn bộ các phần tử (Elements) trong PUList.
     * 
     * @return Danh sách chứa các đối tượng Element
     */
    public List<Element> getElements() { return elements; }

    /**
     * Lấy tổng độ hữu dụng kỳ vọng (total expected utility) của tập mục trên các giao dịch.
     * 
     * @return Giá trị tổng độ hữu dụng kỳ vọng
     */
    public double getTotalExpectedUtility() { return totalExpectedUtility; }

    /**
     * Lấy tổng xác suất (total probability) của tập mục trên các giao dịch.
     * 
     * @return Giá trị tổng xác suất
     */
    public double getTotalProbability() { return totalProbability; }

    /**
     * Lấy tổng độ hỗ trợ kỳ vọng của tập mục.
     * Phương thức này được giữ lại để đảm bảo tương thích ngược.
     * 
     * @return Giá trị tổng độ hỗ trợ kỳ vọng (bằng tổng xác suất)
     */
    public double getTotalSupport() { return totalProbability; } // For compatibility

    /**
     * Lấy tổng độ hữu dụng kỳ vọng còn lại (total remaining expected utility) của tập mục.
     * 
     * @return Giá trị tổng độ hữu dụng kỳ vọng còn lại
     */
    public double getTotalRemainingExpectedUtility() { return totalRemainingExpectedUtility; }

    /**
     * Lớp nội bộ đại diện cho một phần tử (Element) trong danh sách PUList.
     * Lưu trữ thông tin chi tiết của một tập mục X trong một giao dịch cụ thể.
     */
    public static class Element {
        private final int tid;      // Mã giao dịch
        private final double actualUtility;              // Độ hữu dụng thực tế
        private final double probability;                // Xác suất / support kỳ vọng
        private final double expectedUtility;            // Độ hữu dụng kỳ vọng (u * p)
        private final double remainingExpectedUtility;   // Remaining Expected Utility (Các item đứng sau X)

        /**
         * Khởi tạo một Element mới đại diện cho tập mục X trong giao dịch.
         * 
         * @param tid Mã định danh của giao dịch (TID)
         * @param actualUtility Độ hữu dụng thực tế của tập mục trong giao dịch
         * @param probability Xác suất xuất hiện của tập mục trong giao dịch
         * @param expectedUtility Độ hữu dụng kỳ vọng của tập mục trong giao dịch
         * @param remainingExpectedUtility Độ hữu dụng kỳ vọng còn lại của các mục xếp sau trong giao dịch
         */
        public Element(int tid, double actualUtility, double probability, double expectedUtility, double remainingExpectedUtility) {
            this.tid = tid;
            this.actualUtility = actualUtility;
            this.probability = probability;
            this.expectedUtility = expectedUtility;
            this.remainingExpectedUtility = remainingExpectedUtility;
        }

        /**
         * Lấy mã giao dịch (TID).
         * 
         * @return Mã giao dịch dưới dạng số nguyên
         */
        public int getTid() { return tid; }

        /**
         * Lấy độ hữu dụng thực tế (actual utility).
         * 
         * @return Giá trị độ hữu dụng thực tế
         */
        public double getActualUtility() { return actualUtility; }

        /**
         * Lấy xác suất xuất hiện (probability).
         * 
         * @return Xác suất dưới dạng số thực
         */
        public double getProbability() { return probability; }

        /**
         * Lấy độ hỗ trợ kỳ vọng.
         * Phương thức này được giữ lại để tương thích ngược.
         * 
         * @return Độ hỗ trợ kỳ vọng (bằng xác suất xuất hiện)
         */
        public double getExpectedSupport() { return probability; } // For compatibility

        /**
         * Lấy độ hữu dụng kỳ vọng (expected utility).
         * 
         * @return Giá trị độ hữu dụng kỳ vọng
         */
        public double getExpectedUtility() { return expectedUtility; }

        /**
         * Lấy độ hữu dụng kỳ vọng còn lại (remaining expected utility).
         * 
         * @return Giá trị độ hữu dụng kỳ vọng còn lại của các item xếp sau
         */
        public double getRemainingExpectedUtility() { return remainingExpectedUtility; }
    }
}
